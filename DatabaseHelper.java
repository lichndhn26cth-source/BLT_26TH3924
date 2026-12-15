package com.example.quanlylamthem_26th3924;
import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

public class DatabaseHelper extends SQLiteOpenHelper {

    private static final String DB_NAME = "ChamCong.db";
    private static final int DB_VERSION = 1;

    public DatabaseHelper(Context context) {
        super(context, DB_NAME, null, DB_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        String sql = "CREATE TABLE ca_lam (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "ngay TEXT, " +
                "so_gio REAL, " +
                "luong_gio REAL, " +
                "ghi_chu TEXT)";
        db.execSQL(sql);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS ca_lam");
        onCreate(db);
    }

    // 1. Hàm thêm một ca làm mới vào SQLite
    public boolean themCa(String ngay, double soGio, double luongGio, String ghiChu) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put("ngay", ngay);
        values.put("so_gio", soGio);
        values.put("luong_gio", luongGio);
        values.put("ghi_chu", ghiChu);

        long kq = db.insert("ca_lam", null, values);
        return kq != -1;
    }

    // 2. Hàm lấy toàn bộ danh sách ca làm (ca mới nhất xếp trên cùng)
    public Cursor layTatCa() {
        SQLiteDatabase db = this.getReadableDatabase();
        return db.rawQuery("SELECT * FROM ca_lam ORDER BY id DESC", null);
    }

    // 3. Hàm xóa một ca làm theo id
    public boolean xoaCa(int id) {
        SQLiteDatabase db = this.getWritableDatabase();
        int kq = db.delete("ca_lam", "id = ?", new String[]{String.valueOf(id)});
        return kq > 0;
    }
}