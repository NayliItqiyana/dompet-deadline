package com.dompetdeadline.repository;

import com.dompetdeadline.model.*;
import com.dompetdeadline.service.AppService;

import java.sql.*;
import java.time.*;
import java.util.*;

public class TransactionRepository {

    // Mengubah jenis transaksi dari database menjadi enum Java.
    // Mendukung format lama: Pemasukan / Pengeluaran
    // dan format baru: PEMASUKAN / PENGELUARAN.
    private TransactionType parseType(String value) {
        return TransactionType.valueOf(value.trim().toUpperCase(Locale.ROOT));
    }

    private Transaction map(ResultSet r) throws SQLException {
        Transaction t = new Transaction(
            r.getInt("id"),
            LocalDate.parse(r.getString("tanggal")),
            parseType(r.getString("jenis")),
            r.getLong("jumlah"),
            r.getInt("kategori_id"),
            r.getObject("tugas_id") == null
                ? null
                : r.getInt("tugas_id"),
            r.getString("catatan")
        );

        t.setCategoryName(r.getString("category_name"));
        t.setTaskTitle(r.getString("task_title"));

        return t;
    }

    // Mengambil seluruh transaksi.
    public List<Transaction> findAll() throws SQLException {
        List<Transaction> out = new ArrayList<>();

        String q =
            "SELECT tr.*, k.nama category_name, t.judul task_title " +
            "FROM transaksi tr " +
            "JOIN kategori k ON k.id = tr.kategori_id " +
            "LEFT JOIN tugas t ON t.id = tr.tugas_id " +
            "ORDER BY tr.tanggal DESC, tr.id DESC";

        try (
            Connection c = DatabaseManager.getConnection();
            PreparedStatement p = c.prepareStatement(q);
            ResultSet r = p.executeQuery()
        ) {
            while (r.next()) {
                out.add(map(r));
            }
        }

        return out;
    }

    // Menambahkan transaksi.
    public void insert(Transaction t) throws SQLException {
        String q =
            "INSERT INTO transaksi(" +
            "tanggal, jenis, jumlah, kategori_id, tugas_id, catatan" +
            ") VALUES(?,?,?,?,?,?)";

        try (
            Connection c = DatabaseManager.getConnection();
            PreparedStatement p = c.prepareStatement(q)
        ) {
            p.setString(1, t.getDate().toString());
            p.setString(2, t.getType().name());
            p.setLong(3, t.getAmount());
            p.setInt(4, t.getCategoryId());

            if (t.getTaskId() == null) {
                p.setNull(5, Types.INTEGER);
            } else {
                p.setInt(5, t.getTaskId());
            }

            p.setString(6, t.getNote());

            p.executeUpdate();
        }
    }

    // Memperbarui transaksi.
    public void update(Transaction t) throws SQLException {
        String q =
            "UPDATE transaksi SET " +
            "tanggal=?, jenis=?, jumlah=?, kategori_id=?, " +
            "tugas_id=?, catatan=? WHERE id=?";

        try (
            Connection c = DatabaseManager.getConnection();
            PreparedStatement p = c.prepareStatement(q)
        ) {
            p.setString(1, t.getDate().toString());
            p.setString(2, t.getType().name());
            p.setLong(3, t.getAmount());
            p.setInt(4, t.getCategoryId());

            if (t.getTaskId() == null) {
                p.setNull(5, Types.INTEGER);
            } else {
                p.setInt(5, t.getTaskId());
            }

            p.setString(6, t.getNote());
            p.setInt(7, t.getId());

            p.executeUpdate();
        }
    }

    // Menghapus transaksi.
    public void delete(int id) throws SQLException {
        String q = "DELETE FROM transaksi WHERE id=?";

        try (
            Connection c = DatabaseManager.getConnection();
            PreparedStatement p = c.prepareStatement(q)
        ) {
            p.setInt(1, id);
            p.executeUpdate();
        }
    }

    // Menghitung total pemasukan atau pengeluaran dalam periode tertentu.
    public long sumByTypeBetween(
        TransactionType type,
        LocalDate start,
        LocalDate end
    ) throws SQLException {

        String q =
            "SELECT COALESCE(SUM(jumlah), 0) " +
            "FROM transaksi " +
            "WHERE UPPER(jenis)=? " +
            "AND tanggal>=? AND tanggal<?";

        try (
            Connection c = DatabaseManager.getConnection();
            PreparedStatement p = c.prepareStatement(q)
        ) {
            p.setString(1, type.name());
            p.setString(2, start.toString());
            p.setString(3, end.toString());

            try (ResultSet r = p.executeQuery()) {
                return r.next() ? r.getLong(1) : 0;
            }
        }
    }

    // Menghitung biaya transaksi pada tugas yang belum selesai.
    public long activeTaskCost() throws SQLException {
        String q =
            "SELECT COALESCE(SUM(tr.jumlah), 0) " +
            "FROM transaksi tr " +
            "JOIN tugas t ON t.id = tr.tugas_id " +
            "WHERE UPPER(tr.jenis)='PENGELUARAN' " +
            "AND t.selesai=0";

        try (
            Connection c = DatabaseManager.getConnection();
            PreparedStatement p = c.prepareStatement(q);
            ResultSet r = p.executeQuery()
        ) {
            return r.next() ? r.getLong(1) : 0;
        }
    }

    // Menghitung pengeluaran berdasarkan kategori.
    public List<AppService.CategoryExpense> expenseByCategory(
        YearMonth month
    ) throws SQLException {

        List<AppService.CategoryExpense> out = new ArrayList<>();

        String q =
            "SELECT k.nama, COALESCE(SUM(tr.jumlah), 0) " +
            "FROM transaksi tr " +
            "JOIN kategori k ON k.id = tr.kategori_id " +
            "WHERE UPPER(tr.jenis)='PENGELUARAN' " +
            "AND tr.tanggal>=? AND tr.tanggal<? " +
            "GROUP BY k.id, k.nama " +
            "ORDER BY SUM(tr.jumlah) DESC";

        try (
            Connection c = DatabaseManager.getConnection();
            PreparedStatement p = c.prepareStatement(q)
        ) {
            p.setString(1, month.atDay(1).toString());
            p.setString(2, month.plusMonths(1).atDay(1).toString());

            try (ResultSet r = p.executeQuery()) {
                while (r.next()) {
                    out.add(
                        new AppService.CategoryExpense(
                            r.getString(1),
                            r.getLong(2)
                        )
                    );
                }
            }
        }

        return out;
    }
}
