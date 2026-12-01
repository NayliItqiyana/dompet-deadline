
package com.dompetdeadline.repository;

import com.dompetdeadline.model.*;
import java.sql.*;
import java.time.*;
import java.util.*;

public class TaskRepository {

    private Task map(ResultSet r) throws SQLException {
        Task t = new Task(
            r.getInt("id"),
            r.getString("judul"),
            r.getString("mata_kuliah"),
            LocalDateTime.parse(r.getString("tenggat")),
            Priority.valueOf(r.getString("prioritas")),
            r.getInt("selesai") == 1
        );

        t.setTotalCost(r.getLong("total_biaya"));
        return t;
    }

    // Mengambil seluruh tugas
    public List<Task> findAll() throws SQLException {
        List<Task> out = new ArrayList<>();

        String q =
            "SELECT t.*, " +
            "COALESCE(SUM(CASE " +
            "WHEN tr.jenis='PENGELUARAN' THEN tr.jumlah " +
            "ELSE 0 END),0) total_biaya " +
            "FROM tugas t " +
            "LEFT JOIN transaksi tr ON tr.tugas_id=t.id " +
            "GROUP BY t.id " +
            "ORDER BY t.selesai,t.tenggat";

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

    // Mengambil tugas yang belum selesai berdasarkan deadline terdekat
    public List<Task> findUpcoming(int limit) throws SQLException {
        List<Task> out = new ArrayList<>();

        String q =
            "SELECT t.*, " +
            "COALESCE(SUM(CASE " +
            "WHEN tr.jenis='PENGELUARAN' THEN tr.jumlah " +
            "ELSE 0 END),0) total_biaya " +
            "FROM tugas t " +
            "LEFT JOIN transaksi tr ON tr.tugas_id=t.id " +
            "WHERE t.selesai=0 " +
            "GROUP BY t.id " +
            "ORDER BY t.tenggat " +
            "LIMIT ?";

        try (
            Connection c = DatabaseManager.getConnection();
            PreparedStatement p = c.prepareStatement(q)
        ) {
            p.setInt(1, limit);

            try (ResultSet r = p.executeQuery()) {
                while (r.next()) {
                    out.add(map(r));
                }
            }
        }

        return out;
    }

    // Mengambil tugas yang deadline-nya berada dalam rentang waktu tertentu
    public List<Task> findDueWithin(
        LocalDateTime now,
        LocalDateTime until
    ) throws SQLException {

        List<Task> out = new ArrayList<>();

        String q =
            "SELECT t.*, " +
            "COALESCE(SUM(CASE " +
            "WHEN tr.jenis='PENGELUARAN' THEN tr.jumlah " +
            "ELSE 0 END),0) total_biaya " +
            "FROM tugas t " +
            "LEFT JOIN transaksi tr ON tr.tugas_id=t.id " +
            "WHERE t.selesai=0 " +
            "AND t.tenggat>=? " +
            "AND t.tenggat<=? " +
            "GROUP BY t.id " +
            "ORDER BY t.tenggat";

        try (
            Connection c = DatabaseManager.getConnection();
            PreparedStatement p = c.prepareStatement(q)
        ) {
            p.setString(1, now.toString());
            p.setString(2, until.toString());

            try (ResultSet r = p.executeQuery()) {
                while (r.next()) {
                    out.add(map(r));
                }
            }
        }

        return out;
    }

    // Menambahkan tugas
    public void insert(Task t) throws SQLException {
        String q =
            "INSERT INTO tugas(" +
            "judul,mata_kuliah,tenggat,prioritas,selesai" +
            ") VALUES(?,?,?,?,?)";

        try (
            Connection c = DatabaseManager.getConnection();
            PreparedStatement p = c.prepareStatement(q)
        ) {
            p.setString(1, t.getTitle());
            p.setString(2, t.getCourse());
            p.setString(3, t.getDueDate().toString());
            p.setString(4, t.getPriority().name());
            p.setInt(5, t.isCompleted() ? 1 : 0);

            p.executeUpdate();
        }
    }

    // Memperbarui tugas
    public void update(Task t) throws SQLException {
        String q =
            "UPDATE tugas SET " +
            "judul=?,mata_kuliah=?,tenggat=?," +
            "prioritas=?,selesai=? WHERE id=?";

        try (
            Connection c = DatabaseManager.getConnection();
            PreparedStatement p = c.prepareStatement(q)
        ) {
            p.setString(1, t.getTitle());
            p.setString(2, t.getCourse());
            p.setString(3, t.getDueDate().toString());
            p.setString(4, t.getPriority().name());
            p.setInt(5, t.isCompleted() ? 1 : 0);
            p.setInt(6, t.getId());

            p.executeUpdate();
        }
    }

    // Menghapus tugas
    public void delete(int id) throws SQLException {
        String q = "DELETE FROM tugas WHERE id=?";

        try (
            Connection c = DatabaseManager.getConnection();
            PreparedStatement p = c.prepareStatement(q)
        ) {
            p.setInt(1, id);
            p.executeUpdate();
        }
    }
}
