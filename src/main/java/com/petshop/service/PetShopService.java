package com.petshop.service;

import com.petshop.view.MainFrame.ServiceLine;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Statement;
import java.sql.Types;
import java.util.LinkedHashMap;
import java.util.Map;
import com.petshop.config.KoneksiDB;
import com.petshop.dao.ProdukDAO;
import com.petshop.dao.TransaksiDAO;
import com.petshop.model.Produk;
import com.petshop.model.Transaksi;
import java.sql.Connection;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

public class PetShopService {

    private final ProdukDAO produkDAO;
    private final TransaksiDAO transaksiDAO;
    private static final DateTimeFormatter FORMAT_TANGGAL = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    public PetShopService() {
        this.produkDAO = new ProdukDAO();
        this.transaksiDAO = new TransaksiDAO();
    }

    public List<Produk> getSemuaProduk() throws SQLException {
        return produkDAO.getAll();
    }

    public List<Produk> cariProduk(String keyword) throws SQLException {
        if (keyword == null || keyword.trim().isEmpty()) {
            return produkDAO.getAll();
        }
        return produkDAO.cariProduk(keyword.trim());
    }

    public List<Transaksi> getRiwayatTransaksi() throws SQLException {
        return transaksiDAO.getAll();
    }

    public long[] getRingkasanOmzet() throws SQLException {
        return transaksiDAO.getRingkasanOmzet();
    }

    /**
     * Langkah 2: Proses transaksi secara atomik (commit/rollback).
     * Mengikat simpan transaksi + kurangi stok produk dalam satu Connection.
     */
    public int prosesTransaksi(Transaksi trx) throws Exception {
        if (trx.getQty() <= 0) {
            throw new IllegalArgumentException("Jumlah pembelian minimal 1 item.");
        }

        Connection conn = null;
        try {
            conn = KoneksiDB.getConnection();
            conn.setAutoCommit(false); // Mulai transaksi atomik

            // 1. Cek produk & ketersediaan stok
            Produk produk = produkDAO.getById(conn, trx.getProductId());
            if (produk == null) {
                throw new IllegalArgumentException("Produk tidak ditemukan di database.");
            }
            if (produk.getStock() < trx.getQty()) {
                throw new IllegalArgumentException("Stok tidak mencukupi! Sisa stok " + produk.getName() + ": " + produk.getStock());
            }

            // 2. Hitung harga, diskon, dan format tanggal standar YYYY-MM-DD HH:mm:ss
            int hargaSatuan = produk.getPrice();
            int subtotal = hargaSatuan * trx.getQty();
            int diskon = Math.max(0, trx.getDiscountAmount());
            int totalBayar = Math.max(0, subtotal - diskon);

            trx.setNamaProduk(produk.getName());
            trx.setPrice(hargaSatuan);
            trx.setSubtotal(subtotal);
            trx.setTotalBayar(totalBayar);
            if (trx.getCreatedAt() == null || trx.getCreatedAt().isEmpty()) {
                trx.setCreatedAt(LocalDateTime.now().format(FORMAT_TANGGAL));
            }

            // 3. Simpan transaksi & kurangi stok dalam koneksi yang sama
            int idTransaksiBaru = transaksiDAO.insert(conn, trx);
            produkDAO.updateStok(conn, produk.getId(), -trx.getQty());

            conn.commit(); // Permanenkan kedua perubahan sekaligus
            return idTransaksiBaru;

        } catch (Exception e) {
            if (conn != null) {
                try {
                    conn.rollback(); // Batalkan semua perubahan jika terjadi kegagalan
                } catch (SQLException ex) {
                    ex.printStackTrace();
                }
            }
            throw e;
        } finally {
            if (conn != null) {
                try {
                    conn.setAutoCommit(true);
                    conn.close();
                } catch (SQLException ex) {
                    ex.printStackTrace();
                }
            }
        }
    }

    /**
     * Langkah 3: Pembatalan Transaksi (Void) secara atomik.
     * Mengembalikan stok produk ke tabel master dan menghapus catatan transaksi.
     */
    public void batalkanTransaksi(int idTransaksi) throws Exception {
        Connection conn = null;
        try {
            conn = KoneksiDB.getConnection();
            conn.setAutoCommit(false);

            // 1. Ambil daftar item yang dibeli pada transaksi ini
            List<Transaksi> items = transaksiDAO.getItemsBySaleId(conn, idTransaksi);
            if (items.isEmpty()) {
                throw new IllegalArgumentException("Data item transaksi #" + idTransaksi + " tidak ditemukan.");
            }

            // 2. Kembalikan stok masing-masing produk ke tabel products
            for (Transaksi item : items) {
                produkDAO.updateStok(conn, item.getProductId(), item.getQty());
            }

            // 3. Hapus transaksi dari database
            transaksiDAO.delete(conn, idTransaksi);

            conn.commit();

        } catch (Exception e) {
            if (conn != null) {
                try {
                    conn.rollback();
                } catch (SQLException ex) {
                    ex.printStackTrace();
                }
            }
            throw e;
        } finally {
            if (conn != null) {
                try {
                    conn.setAutoCommit(true);
                    conn.close();
                } catch (SQLException ex) {
                    ex.printStackTrace();
                }
            }
        }
    }public record SaleResult(long id, long total, int pointsEarned, Integer memberPoints) {}
    public static final int RUPIAH_PER_POINT = 10000;

    public SaleResult prosesTransaksiKeranjang(Integer memberId, Map<Integer, Integer> products, List<ServiceLine> services, String paymentMethod) throws Exception {
        if (products.isEmpty() && services.isEmpty()) {
            throw new IllegalArgumentException("Keranjang masih kosong");
        }
        Connection c = null;
        try {
            c = KoneksiDB.getConnection();
            c.setAutoCommit(false);

            if (memberId != null) {
                try (PreparedStatement p = c.prepareStatement("SELECT name FROM members WHERE id=?")) {
                    p.setInt(1, memberId);
                    try (ResultSet r = p.executeQuery()) {
                        if (!r.next()) throw new IllegalArgumentException("Member tidak ditemukan");
                    }
                }
            }

            long total = 0;
            Map<Integer, Object[]> info = new LinkedHashMap<>();
            for (var e : products.entrySet()) {
                Produk prod = produkDAO.getById(c, e.getKey());
                if (prod == null) throw new IllegalArgumentException("Produk tidak ditemukan");
                if (prod.getStock() < e.getValue()) {
                    throw new IllegalArgumentException("Stok " + prod.getName() + " tidak mencukupi (sisa " + prod.getStock() + ")");
                }
                info.put(e.getKey(), new Object[]{prod.getName(), prod.getPrice()});
                total += (long) prod.getPrice() * e.getValue();
            }

            for (var sv : services) {
                if (sv.bookingId() != null) {
                    try (PreparedStatement p = c.prepareStatement("SELECT sale_id FROM service_bookings WHERE id=?")) {
                        p.setInt(1, sv.bookingId());
                        try (ResultSet r = p.executeQuery()) {
                            if (!r.next()) throw new IllegalArgumentException("Jadwal layanan tidak ditemukan");
                            r.getInt(1);
                            if (!r.wasNull()) throw new IllegalArgumentException("Layanan " + sv.name() + " sudah pernah ditagih");
                        }
                    }
                }
                total += sv.price();
            }

            int earned = memberId == null ? 0 : (int) (total / RUPIAH_PER_POINT);
            String waktuSekarang = LocalDateTime.now().format(FORMAT_TANGGAL);
            long saleId;

            try (PreparedStatement p = c.prepareStatement(
                    "INSERT INTO sales(member_id,subtotal,points_earned,payment_method,payment_status,created_at) VALUES(?,?,?,?,'Lunas',?)",
                    Statement.RETURN_GENERATED_KEYS)) {
                if (memberId == null) p.setNull(1, Types.INTEGER);
                else p.setInt(1, memberId);
                p.setLong(2, total);
                p.setInt(3, earned);
                p.setString(4, paymentMethod);
                p.setString(5, waktuSekarang);
                p.executeUpdate();
                try (ResultSet r = p.getGeneratedKeys()) {
                    if (!r.next()) throw new SQLException("Gagal membuat transaksi");
                    saleId = r.getLong(1);
                }
            }

            for (var e : products.entrySet()) {
                Object[] pi = info.get(e.getKey());
                int price = (Integer) pi[1];
                try (PreparedStatement q = c.prepareStatement("INSERT INTO sale_items(sale_id,product_id,product_name,qty,price,line_total) VALUES(?,?,?,?,?,?)")) {
                    q.setLong(1, saleId);
                    q.setInt(2, e.getKey());
                    q.setString(3, (String) pi[0]);
                    q.setInt(4, e.getValue());
                    q.setInt(5, price);
                    q.setLong(6, (long) price * e.getValue());
                    q.executeUpdate();
                }
                produkDAO.updateStok(c, e.getKey(), -e.getValue());
            }

            for (var sv : services) {
                Integer bid = sv.bookingId();
                if (bid != null) {
                    try (PreparedStatement q = c.prepareStatement("UPDATE service_bookings SET sale_id=? WHERE id=? AND sale_id IS NULL")) {
                        q.setLong(1, saleId);
                        q.setInt(2, bid);
                        q.executeUpdate();
                    }
                }
                try (PreparedStatement q = c.prepareStatement("INSERT INTO sale_services(sale_id,booking_id,service_name,pet_name,price) VALUES(?,?,?,?,?)")) {
                    q.setLong(1, saleId);
                    if (bid == null) q.setNull(2, Types.INTEGER);
                    else q.setInt(2, bid);
                    q.setString(3, sv.name());
                    q.setString(4, sv.pet());
                    q.setInt(5, sv.price());
                    q.executeUpdate();
                }
            }

            Integer newPoints = null;
            if (memberId != null) {
                try (PreparedStatement p = c.prepareStatement("UPDATE members SET points=points+? WHERE id=?")) {
                    p.setInt(1, earned);
                    p.setInt(2, memberId);
                    p.executeUpdate();
                }
                try (PreparedStatement p = c.prepareStatement("SELECT points FROM members WHERE id=?")) {
                    p.setInt(1, memberId);
                    try (ResultSet r = p.executeQuery()) {
                        if (r.next()) newPoints = r.getInt(1);
                    }
                }
            }

            c.commit();
            return new SaleResult(saleId, total, earned, newPoints);
        } catch (Exception e) {
            if (c != null) c.rollback();
            throw e;
        } finally {
            if (c != null) {
                c.setAutoCommit(true);
                c.close();
            }
        }
    }
}
