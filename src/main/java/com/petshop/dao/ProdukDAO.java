package com.petshop.dao;

import com.petshop.config.KoneksiDB;
import com.petshop.model.Produk;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class ProdukDAO {

    public List<Produk> getAll() throws SQLException {
        List<Produk> list = new ArrayList<>();
        String sql = "SELECT id, name, category, price, stock, min_stock, image, cost_price FROM products ORDER BY name ASC";
        try (Connection conn = KoneksiDB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(mapRow(rs));
            }
        }
        return list;
    }

    // Pencarian menggunakan LIKE ? (Target Langkah 2)
    public List<Produk> cariProduk(String keyword) throws SQLException {
        List<Produk> list = new ArrayList<>();
        String sql = "SELECT id, name, category, price, stock, min_stock, image, cost_price FROM products WHERE name LIKE ? OR category LIKE ? ORDER BY name ASC";
        try (Connection conn = KoneksiDB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            String pola = "%" + keyword + "%";
            ps.setString(1, pola);
            ps.setString(2, pola);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRow(rs));
                }
            }
        }
        return list;
    }

    public Produk getById(Connection conn, int idProduk) throws SQLException {
        String sql = "SELECT id, name, category, price, stock, min_stock, image, cost_price FROM products WHERE id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idProduk);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapRow(rs);
                }
            }
        }
        return null;
    }

    public void insert(Produk p) throws SQLException {
        String sql = "INSERT INTO products(name, category, price, stock, min_stock, image, cost_price) VALUES(?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = KoneksiDB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, p.getName());
            ps.setString(2, p.getCategory());
            ps.setInt(3, p.getPrice());
            ps.setInt(4, p.getStock());
            ps.setInt(5, p.getMinStock());
            ps.setString(6, p.getImage());
            ps.setInt(7, p.getCostPrice());
            ps.executeUpdate();
        }
    }

    public void update(Produk p) throws SQLException {
        String sql = "UPDATE products SET name = ?, category = ?, price = ?, stock = ?, min_stock = ?, image = ?, cost_price = ? WHERE id = ?";
        try (Connection conn = KoneksiDB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, p.getName());
            ps.setString(2, p.getCategory());
            ps.setInt(3, p.getPrice());
            ps.setInt(4, p.getStock());
            ps.setInt(5, p.getMinStock());
            ps.setString(6, p.getImage());
            ps.setInt(7, p.getCostPrice());
            ps.setInt(8, p.getId());
            ps.executeUpdate();
        }
    }

    public void delete(int id) throws SQLException {
        String sql = "DELETE FROM products WHERE id = ?";
        try (Connection conn = KoneksiDB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.executeUpdate();
        }
    }

    // Menerima Connection dari luar untuk transaksi atomik (kurangi stok saat jual / kembalikan stok saat void)
    public void updateStok(Connection conn, int idProduk, int deltaStok) throws SQLException {
        String sql = "UPDATE products SET stock = stock + ? WHERE id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, deltaStok);
            ps.setInt(2, idProduk);
            ps.executeUpdate();
        }
    }

    private Produk mapRow(ResultSet rs) throws SQLException {
        return new Produk(
                rs.getInt("id"),
                rs.getString("name"),
                rs.getString("category"),
                rs.getInt("price"),
                rs.getInt("stock"),
                rs.getInt("min_stock"),
                rs.getString("image"),
                rs.getInt("cost_price")
        );
    }
}
