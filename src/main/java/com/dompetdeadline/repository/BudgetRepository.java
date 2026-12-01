package com.dompetdeadline.repository;

import com.dompetdeadline.model.Budget;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.List;

public class BudgetRepository {

    private Budget map(ResultSet r) throws SQLException {
        Budget budget = new Budget(
            r.getInt("id"),
            YearMonth.parse(r.getString("bulan")),
            r.getInt("kategori_id"),
            r.getString("category_name"),
            r.getLong("jumlah"),
            r.getLong("spent")
        );

        return budget;
    }

    public List<Budget> findByMonth(YearMonth month) throws SQLException {
        List<Budget> out = new ArrayList<>();

        String q =
            "SELECT a.id, a.bulan, a.kategori_id, a.jumlah, " +
            "k.nama AS category_name, " +
            "COALESCE(SUM( " +
            "    CASE " +
            "        WHEN UPPER(tr.jenis)='PENGELUARAN' " +
            "        THEN tr.jumlah " +
            "        ELSE 0 " +
            "    END " +
            "), 0) AS spent " +
            "FROM anggaran a " +
            "JOIN kategori k ON k.id = a.kategori_id " +
            "LEFT JOIN transaksi tr " +
            "    ON tr.kategori_id = a.kategori_id " +
            "    AND tr.tanggal >= ? " +
            "    AND tr.tanggal < ? " +
            "GROUP BY a.id, a.bulan, a.kategori_id, a.jumlah, k.nama " +
            "ORDER BY k.nama";

        try (
            Connection c = DatabaseManager.getConnection();
            PreparedStatement p = c.prepareStatement(q)
        ) {
            p.setString(1, month.atDay(1).toString());
            p.setString(
                2,
                month.plusMonths(1).atDay(1).toString()
            );

            try (ResultSet r = p.executeQuery()) {
                while (r.next()) {
                    out.add(map(r));
                }
            }
        }

        return out;
    }

    public void insert(Budget budget) throws SQLException {
        String q =
            "INSERT INTO anggaran(" +
            "bulan, kategori_id, jumlah" +
            ") VALUES(?,?,?)";

        try (
            Connection c = DatabaseManager.getConnection();
            PreparedStatement p = c.prepareStatement(q)
        ) {
            p.setString(1, budget.getMonth().toString());
            p.setInt(2, budget.getCategoryId());
            p.setLong(3, budget.getAmount());

            p.executeUpdate();
        }
    }

    public void update(Budget budget) throws SQLException {
        String q =
            "UPDATE anggaran SET " +
            "bulan=?, kategori_id=?, jumlah=? " +
            "WHERE id=?";

        try (
            Connection c = DatabaseManager.getConnection();
            PreparedStatement p = c.prepareStatement(q)
        ) {
            p.setString(1, budget.getMonth().toString());
            p.setInt(2, budget.getCategoryId());
            p.setLong(3, budget.getAmount());
            p.setInt(4, budget.getId());

            p.executeUpdate();
        }
    }

    public void delete(int id) throws SQLException {
        String q = "DELETE FROM anggaran WHERE id=?";

        try (
            Connection c = DatabaseManager.getConnection();
            PreparedStatement p = c.prepareStatement(q)
        ) {
            p.setInt(1, id);
            p.executeUpdate();
        }
    }
}