package com.petshop.dao;

import com.petshop.config.KoneksiDB;
import com.petshop.model.StockPurchase;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class StockPurchaseDAO {

    public void insertPurchase(Connection c, int productId, String supplier, int qty, int unitCost, String date) throws SQLException {
        String sql = "INSERT INTO stock_purchases(product_id, supplier_name, qty, unit_cost, purchase_date) VALUES(?,?,?,?,?)";
        try (PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, productId);
            ps.setString(2, supplier);
            ps.setInt(3, qty);
            ps.setInt(4, unitCost);
            ps.setString(5, date);
            ps.executeUpdate();
        }
    }

    public void addMasterProductStock(Connection c, int productId, int qty, int unitCost) throws SQLException {
        String sql = "UPDATE products SET stock = stock + ?, cost_price = ? WHERE id = ?";
        try (PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, qty);
            ps.setInt(2, unitCost);
            ps.setInt(3, productId);
            if (ps.executeUpdate() == 0) {
                throw new SQLException("Produk master dengan ID " + productId + " tidak ditemukan!");
            }
        }
    }

    // 1. Query INNER JOIN: Menampilkan nama produk & kategori dari tabel master products
    public List<StockPurchase> findAllPurchases() throws SQLException {
        List<StockPurchase> list = new ArrayList<>();
        String sql = "SELECT sp.id, sp.product_id, p.name || ' (' || p.category || ')' AS product_name, "
                   + "sp.supplier_name, sp.qty, sp.unit_cost, sp.purchase_date "
                   + "FROM stock_purchases sp "
                   + "INNER JOIN products p ON sp.product_id = p.id "
                   + "ORDER BY sp.id DESC";
        try (Connection c = KoneksiDB.getConnection();
             PreparedStatement ps = c.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(new StockPurchase(
                    rs.getInt("id"),
                    rs.getInt("product_id"),
                    rs.getString("product_name"),
                    rs.getString("supplier_name"),
                    rs.getInt("qty"),
                    rs.getInt("unit_cost"),
                    rs.getString("purchase_date")
                ));
            }
        }
        return list;
    }

    // 2. Helper Void/Return: Hapus data transaksi restock berdasarkan ID
    public void deletePurchase(Connection c, int purchaseId) throws SQLException {
        String sql = "DELETE FROM stock_purchases WHERE id = ?";
        try (PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, purchaseId);
            if (ps.executeUpdate() == 0) {
                throw new SQLException("Data riwayat restock tidak ditemukan.");
            }
        }
    }

    // 2. Helper Void/Return: Kembalikan (kurangi kembali) stok produk master saat restock dibatalkan
    public void revertMasterProductStock(Connection c, int productId, int qty) throws SQLException {
        String sql = "UPDATE products SET stock = stock - ? WHERE id = ? AND stock >= ?";
        try (PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, qty);
            ps.setInt(2, productId);
            ps.setInt(3, qty);
            if (ps.executeUpdate() == 0) {
                throw new SQLException("Gagal void: stok master saat ini lebih kecil dari jumlah yang akan dikembalikan!");
            }
        }
    }

    // 3. Fungsi Agregasi SQL (COUNT & SUM) untuk Panel Ringkasan Statistik (Summary Bar)
    public long[] getPurchaseSummaryStats() throws SQLException {
        String sql = "SELECT COUNT(*) AS total_trx, COALESCE(SUM(qty * unit_cost), 0) AS total_nilai FROM stock_purchases";
        try (Connection c = KoneksiDB.getConnection();
             PreparedStatement ps = c.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            if (rs.next()) {
                return new long[]{rs.getLong("total_trx"), rs.getLong("total_nilai")};
            }
        }
        return new long[]{0, 0};
    }

    // Live Search menggunakan query SQL LIKE
    public List<Object[]> searchProductsLike(String keyword) throws SQLException {
        List<Object[]> result = new ArrayList<>();
        String sql = "SELECT id, name, category, price, stock, min_stock FROM products "
                   + "WHERE name LIKE ? OR category LIKE ? ORDER BY id ASC";
        try (Connection c = KoneksiDB.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            String pattern = "%" + keyword + "%";
            ps.setString(1, pattern);
            ps.setString(2, pattern);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    result.add(new Object[]{
                        rs.getInt("id"),
                        rs.getString("name"),
                        rs.getString("category"),
                        rs.getInt("price"),
                        rs.getInt("stock"),
                        rs.getInt("min_stock")
                    });
                }
            }
        }
        return result;
    }
}