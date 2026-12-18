package com.petshop.service;

import com.petshop.config.KoneksiDB;
import com.petshop.dao.StockPurchaseDAO;
import com.petshop.model.StockPurchase;
import java.sql.Connection;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;

public class StockPurchaseService {

    private final StockPurchaseDAO dao = new StockPurchaseDAO();

    public void recordStockPurchase(int productId, String supplier, int qty, int unitCost) throws SQLException {
        if (qty <= 0 || unitCost < 0) {
            throw new IllegalArgumentException("Jumlah stok harus lebih dari 0 dan harga modal tidak boleh negatif.");
        }
        Connection c = KoneksiDB.getConnection();
        try {
            c.setAutoCommit(false);
            dao.insertPurchase(c, productId, supplier, qty, unitCost, LocalDate.now().toString());
            dao.addMasterProductStock(c, productId, qty, unitCost);
            c.commit();
        } catch (Exception ex) {
            try { c.rollback(); } catch (SQLException ignored) {}
            throw new SQLException("Transaksi dibatalkan (Rollback): " + ex.getMessage(), ex);
        } finally {
            try { c.setAutoCommit(true); c.close(); } catch (SQLException ignored) {}
        }
    }

    // Fitur Void / Return atomik dengan commit() & rollback()
    public void voidStockPurchase(int purchaseId, int productId, int qty) throws SQLException {
        Connection c = KoneksiDB.getConnection();
        try {
            c.setAutoCommit(false); // Mulai transaksi atomik

            // 1. Hapus record transaksi restock
            dao.deletePurchase(c, purchaseId);

            // 2. Kembalikan (kurangi kembali) stok pada tabel master products
            dao.revertMasterProductStock(c, productId, qty);

            c.commit(); // Simpan permanen jika kedua langkah sukses
        } catch (Exception ex) {
            try { c.rollback(); } catch (SQLException ignored) {}
            throw new SQLException("Void gagal, perubahan dibatalkan (Rollback): " + ex.getMessage(), ex);
        } finally {
            try { c.setAutoCommit(true); c.close(); } catch (SQLException ignored) {}
        }
    }

    public List<StockPurchase> getPurchaseHistory() throws SQLException {
        return dao.findAllPurchases();
    }

    public long[] getPurchaseStats() throws SQLException {
        return dao.getPurchaseSummaryStats();
    }

    public List<Object[]> liveSearchProducts(String keyword) throws SQLException {
        return dao.searchProductsLike(keyword == null ? "" : keyword.trim());
    }
}