
package com.dompetdeadline.repository;

import com.dompetdeadline.model.*;

import java.sql.*;
import java.util.*;

public class CategoryRepository {

    // Membaca jenis kategori dari database.
    // Mendukung format lama dan format huruf kapital.
    private TransactionType parseType(String value) {
        return TransactionType.valueOf(
            value.trim().toUpperCase(Locale.ROOT)
        );
    }

    // Menyimpan jenis kategori sesuai constraint database lama.
    private String toDatabaseType(TransactionType type) {
        if (type == TransactionType.PEMASUKAN) {
            return "Pemasukan";
        }

        return "Pengeluaran";
    }

    // Mengambil seluruh kategori.
    public List<Category> findAll() throws SQLException {
        List<Category> out = new ArrayList<>();

        String q =
            "SELECT id, nama, jenis " +
            "FROM kategori " +
            "ORDER BY jenis, nama";

        try (
            Connection c = DatabaseManager.getConnection();
            PreparedStatement p = c.prepareStatement(q);
            ResultSet r = p.executeQuery()
        ) {
            while (r.next()) {
                Category category = new Category(
                    r.getInt("id"),
                    r.getString("nama"),
                    parseType(r.getString("jenis"))
                );

                out.add(category);
            }
        }

        return out;
    }

    // Menambahkan kategori baru.
    public void insert(Category x) throws SQLException {
        String q =
            "INSERT INTO kategori(nama, jenis) VALUES(?, ?)";

        try (
            Connection c = DatabaseManager.getConnection();
            PreparedStatement p = c.prepareStatement(q)
        ) {
            p.setString(1, x.getName());
            p.setString(2, toDatabaseType(x.getType()));

            p.executeUpdate();
        }
    }

    // Memperbarui kategori.
    public void update(Category x) throws SQLException {
        String q =
            "UPDATE kategori " +
            "SET nama=?, jenis=? " +
            "WHERE id=?";

        try (
            Connection c = DatabaseManager.getConnection();
            PreparedStatement p = c.prepareStatement(q)
        ) {
            p.setString(1, x.getName());
            p.setString(2, toDatabaseType(x.getType()));
            p.setInt(3, x.getId());

            p.executeUpdate();
        }
    }

    // Menghapus kategori.
    public void delete(int id) throws SQLException {
        String q = "DELETE FROM kategori WHERE id=?";

        try (
            Connection c = DatabaseManager.getConnection();
            PreparedStatement p = c.prepareStatement(q)
        ) {
            p.setInt(1, id);
            p.executeUpdate();
        }
    }
}
