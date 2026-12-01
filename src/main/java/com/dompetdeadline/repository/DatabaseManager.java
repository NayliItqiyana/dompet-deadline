package com.dompetdeadline.repository;
import java.io.File; import java.sql.*;
public final class DatabaseManager {
    private static final String DIR = System.getProperty("user.home") + File.separator + ".dompetdeadline";
    private static final String URL = "jdbc:sqlite:" + DIR + File.separator + "dompet_deadline.db";
    private DatabaseManager(){}
    public static void initialize() throws SQLException {
        new File(DIR).mkdirs();
        try(Connection c=getConnection(); Statement s=c.createStatement()){
            s.execute("PRAGMA foreign_keys = ON");
            s.execute("CREATE TABLE IF NOT EXISTS kategori (id INTEGER PRIMARY KEY AUTOINCREMENT, nama TEXT NOT NULL UNIQUE, jenis TEXT NOT NULL CHECK(jenis IN ('PEMASUKAN','PENGELUARAN')))" );
            s.execute("CREATE TABLE IF NOT EXISTS tugas (id INTEGER PRIMARY KEY AUTOINCREMENT, judul TEXT NOT NULL, mata_kuliah TEXT NOT NULL, tenggat TEXT NOT NULL, prioritas TEXT NOT NULL CHECK(prioritas IN ('TINGGI','SEDANG','RENDAH')), selesai INTEGER NOT NULL DEFAULT 0)" );
            s.execute("CREATE TABLE IF NOT EXISTS transaksi (id INTEGER PRIMARY KEY AUTOINCREMENT, tanggal TEXT NOT NULL, jenis TEXT NOT NULL CHECK(jenis IN ('PEMASUKAN','PENGELUARAN')), jumlah INTEGER NOT NULL CHECK(jumlah > 0), kategori_id INTEGER NOT NULL, tugas_id INTEGER NULL, catatan TEXT, FOREIGN KEY(kategori_id) REFERENCES kategori(id) ON DELETE RESTRICT, FOREIGN KEY(tugas_id) REFERENCES tugas(id) ON DELETE SET NULL)" );
            seedCategories(c);
        }
    }
    private static void seedCategories(Connection c) throws SQLException {
        String sql="INSERT OR IGNORE INTO kategori(nama,jenis) VALUES(?,?)";
        try(PreparedStatement p=c.prepareStatement(sql)){
            String[][] rows={{"Makanan","PENGELUARAN"},{"Transportasi","PENGELUARAN"},{"Kuliah","PENGELUARAN"},{"Print","PENGELUARAN"},{"Internet","PENGELUARAN"},{"Hiburan","PENGELUARAN"},{"Uang Bulanan","PEMASUKAN"},{"Beasiswa","PEMASUKAN"},{"Freelance","PEMASUKAN"},{"Hadiah","PEMASUKAN"}};
            for(String[] r:rows){p.setString(1,r[0]);p.setString(2,r[1]);p.addBatch();} p.executeBatch();
        }
    }
    public static Connection getConnection() throws SQLException { Connection c=DriverManager.getConnection(URL); c.createStatement().execute("PRAGMA foreign_keys = ON"); return c; }
    public static String getDatabasePath(){return URL.substring("jdbc:sqlite:".length());}
}
