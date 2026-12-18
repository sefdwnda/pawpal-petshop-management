package com.petshop.dao;

import com.petshop.config.KoneksiDB;
import com.petshop.model.Transaksi;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;

public class TransaksiDAO {

    // Insert atomik menggunakan Connection dari PetShopService
    public int insert(Connection conn, Transaksi trx) throws SQLException {
        String sqlSale = "INSERT INTO sales(member_id, subtotal, discount_amount, points_earned, payment_method, payment_status, created_at) VALUES(?, ?, ?, ?, ?, ?, ?)";
        int generatedSaleId;

        try (PreparedStatement ps = conn.prepareStatement(sqlSale, Statement.RETURN_GENERATED_KEYS)) {
            if (trx.getMemberId() != null && trx.getMemberId() > 0) {
                ps.setInt(1, trx.getMemberId());
            } else {
                ps.setNull(1, Types.INTEGER);
            }
            ps.setInt(2, trx.getTotalBayar());
            ps.setInt(3, trx.getDiscountAmount());
            ps.setInt(4, trx.getPointsEarned());
            ps.setString(5, trx.getPaymentMethod() != null ? trx.getPaymentMethod() : "Tunai");
            ps.setString(6, trx.getPaymentStatus() != null ? trx.getPaymentStatus() : "Lunas");
            ps.setString(7, trx.getCreatedAt());
            ps.executeUpdate();

            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    generatedSaleId = keys.getInt(1);
                } else {
                    throw new SQLException("Gagal mendapatkan ID transaksi baru.");
                }
            }
        }

        String sqlItem = "INSERT INTO sale_items(sale_id, product_id, product_name, qty, price, line_total) VALUES(?, ?, ?, ?, ?, ?)";
        try (PreparedStatement psItem = conn.prepareStatement(sqlItem)) {
            psItem.setInt(1, generatedSaleId);
            psItem.setInt(2, trx.getProductId());
            psItem.setString(3, trx.getNamaProduk());
            psItem.setInt(4, trx.getQty());
            psItem.setInt(5, trx.getPrice());
            psItem.setInt(6, trx.getTotalBayar());
            psItem.executeUpdate();
        }

        return generatedSaleId;
    }

    // INNER JOIN antara tabel transaksi (sales + sale_items) dengan master produk (products)
    public List<Transaksi> getAll() throws SQLException {
        List<Transaksi> list = new ArrayList<>();
        String sql = "SELECT s.id, s.member_id, si.product_id, p.name AS nama_produk, si.qty, si.price, "
                   + "s.subtotal, s.discount_amount, s.points_earned, s.payment_method, s.payment_status, s.created_at "
                   + "FROM sales s "
                   + "INNER JOIN sale_items si ON s.id = si.sale_id "
                   + "INNER JOIN products p ON si.product_id = p.id "
                   + "ORDER BY s.id DESC";

        try (Connection conn = KoneksiDB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Transaksi t = new Transaksi();
                t.setId(rs.getInt("id"));
                int memId = rs.getInt("member_id");
                t.setMemberId(rs.wasNull() ? null : memId);
                t.setProductId(rs.getInt("product_id"));
                t.setNamaProduk(rs.getString("nama_produk"));
                t.setQty(rs.getInt("qty"));
                t.setPrice(rs.getInt("price"));
                t.setSubtotal(rs.getInt("subtotal"));
                t.setDiscountAmount(rs.getInt("discount_amount"));
                t.setTotalBayar(rs.getInt("subtotal"));
                t.setPointsEarned(rs.getInt("points_earned"));
                t.setPaymentMethod(rs.getString("payment_method"));
                t.setPaymentStatus(rs.getString("payment_status"));
                t.setCreatedAt(rs.getString("created_at"));
                list.add(t);
            }
        }
        return list;
    }

    // Ambil detail item transaksi berdasarkan ID transaksi (dipakai saat Void untuk tahu berapa stok dikembalikan)
    public List<Transaksi> getItemsBySaleId(Connection conn, int idTransaksi) throws SQLException {
        List<Transaksi> items = new ArrayList<>();
        String sql = "SELECT product_id, product_name, qty, price, line_total FROM sale_items WHERE sale_id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idTransaksi);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Transaksi t = new Transaksi();
                    t.setId(idTransaksi);
                    t.setProductId(rs.getInt("product_id"));
                    t.setNamaProduk(rs.getString("product_name"));
                    t.setQty(rs.getInt("qty"));
                    t.setPrice(rs.getInt("price"));
                    t.setTotalBayar(rs.getInt("line_total"));
                    items.add(t);
                }
            }
        }
        return items;
    }

    // Hapus transaksi secara atomik (dipanggil dari PetShopService saat Void)
    public void delete(Connection conn, int idTransaksi) throws SQLException {
        try (PreparedStatement psItem = conn.prepareStatement("DELETE FROM sale_items WHERE sale_id = ?")) {
            psItem.setInt(1, idTransaksi);
            psItem.executeUpdate();
        }
        try (PreparedStatement psService = conn.prepareStatement("DELETE FROM sale_services WHERE sale_id = ?")) {
            psService.setInt(1, idTransaksi);
            psService.executeUpdate();
        }
        try (PreparedStatement psSale = conn.prepareStatement("DELETE FROM sales WHERE id = ?")) {
            psSale.setInt(1, idTransaksi);
            psSale.executeUpdate();
        }
    }

    // Agregasi SQL: menghitung jumlah transaksi dan total omzet
    public long[] getRingkasanOmzet() throws SQLException {
        String sql = "SELECT COUNT(*) AS jml, COALESCE(SUM(subtotal), 0) AS omzet FROM sales";
        try (Connection conn = KoneksiDB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            if (rs.next()) {
                return new long[]{rs.getLong("jml"), rs.getLong("omzet")};
            }
        }
        return new long[]{0L, 0L};
    }
    public List<Object[]> getLaporanByTanggal(String tglMulai, String tglAkhir) throws SQLException {
        List<Object[]> list = new ArrayList<>();
        String sql = "SELECT s.id, s.created_at, COALESCE(m.name, 'Umum') AS pelanggan, "
                   + "s.payment_method, s.subtotal "
                   + "FROM sales s "
                   + "LEFT JOIN members m ON s.member_id = m.id "
                   + "WHERE DATE(s.created_at) BETWEEN ? AND ? "
                   + "ORDER BY s.created_at ASC";

        try (Connection conn = KoneksiDB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, tglMulai);
            ps.setString(2, tglAkhir);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(new Object[]{
                        "TRX-" + rs.getInt("id"),
                        rs.getString("created_at"),
                        rs.getString("pelanggan"),
                        rs.getString("payment_method"),
                        rs.getInt("subtotal")
                    });
                }
            }
        }
        return list;
    }
}
