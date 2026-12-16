package com.example.quanlylamthem_26th3924;
import android.app.DatePickerDialog;
import android.database.Cursor;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import java.text.DecimalFormat;
import java.util.ArrayList;
import java.util.Calendar;

public class MainActivity extends AppCompatActivity {

    EditText edtNgay, edtSoGio, edtLuongGio, edtGhiChu;
    Button btnLuu;
    TextView tvTongKet;
    ListView lvCaLam;

    DatabaseHelper db;
    ArrayList<String> listHienThi;
    ArrayList<Integer> listId;
    ArrayAdapter<String> adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        edtNgay = findViewById(R.id.edtNgay);
        edtSoGio = findViewById(R.id.edtSoGio);
        edtLuongGio = findViewById(R.id.edtLuongGio);
        edtGhiChu = findViewById(R.id.edtGhiChu);
        btnLuu = findViewById(R.id.btnLuu);
        tvTongKet = findViewById(R.id.tvTongKet);
        lvCaLam = findViewById(R.id.lvCaLam);

        db = new DatabaseHelper(this);
        listHienThi = new ArrayList<>();
        listId = new ArrayList<>();
        adapter = new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, listHienThi);
        lvCaLam.setAdapter(adapter);

        datNgayHomNay();
        loadData();

        edtNgay.setOnClickListener(v -> {
            Calendar c = Calendar.getInstance();
            DatePickerDialog dialog = new DatePickerDialog(this, (view, year, month, dayOfMonth) -> {
                String ngayChon = String.format("%02d/%02d/%d", dayOfMonth, month + 1, year);
                edtNgay.setText(ngayChon);
            }, c.get(Calendar.YEAR), c.get(Calendar.MONTH), c.get(Calendar.DAY_OF_MONTH));
            dialog.show();
        });

        btnLuu.setOnClickListener(v -> luuCaLam());

        lvCaLam.setOnItemLongClickListener((parent, view, position, id) -> {
            int idCanXoa = listId.get(position);
            new AlertDialog.Builder(this)
                    .setTitle("Xác nhận xóa")
                    .setMessage("Bạn có chắc muốn xóa ca làm này không?")
                    .setPositiveButton("Xóa", (dialog, which) -> {
                        if (db.xoaCa(idCanXoa)) {
                            Toast.makeText(this, "Đã xóa ca làm!", Toast.LENGTH_SHORT).show();
                            loadData();
                        }
                    })
                    .setNegativeButton("Hủy", null)
                    .show();
            return true;
        });
    }

    private void datNgayHomNay() {
        Calendar c = Calendar.getInstance();
        String homNay = String.format("%02d/%02d/%d",
                c.get(Calendar.DAY_OF_MONTH), c.get(Calendar.MONTH) + 1, c.get(Calendar.YEAR));
        edtNgay.setText(homNay);
    }

    private void luuCaLam() {
        String ngay = edtNgay.getText().toString().trim();
        String strGio = edtSoGio.getText().toString().trim();
        String strLuong = edtLuongGio.getText().toString().trim();
        String ghiChu = edtGhiChu.getText().toString().trim();

        if (strGio.isEmpty() || strLuong.isEmpty()) {
            Toast.makeText(this, "Vui lòng nhập đủ số giờ và lương/giờ!", Toast.LENGTH_SHORT).show();
            return;
        }

        double soGio = Double.parseDouble(strGio);
        double luongGio = Double.parseDouble(strLuong);

        if (soGio <= 0 || soGio > 24) {
            Toast.makeText(this, "Số giờ làm phải từ 0 đến 24 giờ!", Toast.LENGTH_SHORT).show();
            return;
        }

        if (ghiChu.isEmpty()) {
            ghiChu = "Làm thêm";
        }

        if (db.themCa(ngay, soGio, luongGio, ghiChu)) {
            Toast.makeText(this, "Đã lưu ca làm!", Toast.LENGTH_SHORT).show();
            edtSoGio.setText("");
            edtGhiChu.setText("");
            loadData();
        } else {
            Toast.makeText(this, "Lỗi khi lưu dữ liệu!", Toast.LENGTH_SHORT).show();
        }
    }

    private void loadData() {
        listHienThi.clear();
        listId.clear();

        double tongGio = 0;
        double tongTien = 0;
        DecimalFormat df = new DecimalFormat("#,###");

        Cursor cursor = db.layTatCa();
        while (cursor.moveToNext()) {
            int id = cursor.getInt(0);
            String ngay = cursor.getString(1);
            double soGio = cursor.getDouble(2);
            double luongGio = cursor.getDouble(3);
            String ghiChu = cursor.getString(4);

            double thanhTien = soGio * luongGio;
            tongGio += soGio;
            tongTien += thanhTien;

            String dong = ngay + " | " + soGio + "h × " + df.format(luongGio) + "đ = " + df.format(thanhTien) + "đ\nGhi chú: " + ghiChu;
            listId.add(id);
            listHienThi.add(dong);
        }
        cursor.close();

        adapter.notifyDataSetChanged();
        tvTongKet.setText("Tổng: " + tongGio + " giờ - " + df.format(tongTien) + " VNĐ");
    }
}