package com.petshop.dao;

import com.petshop.config.KoneksiDB;
import com.petshop.model.Pengguna;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class PenggunaDAO {

    public Pengguna findByUsername(String username) throws SQLException {
        String sql = "SELECT id, username, password, nama_lengkap, role FROM pengguna WHERE username = ?";
        try (Connection conn = KoneksiDB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, username);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return new Pengguna(
                        rs.getInt("id"),
                        rs.getString("username"),
                        rs.getString("password"),
                        rs.getString("nama_lengkap"),
                        rs.getString("role")
                    );
                }
            }
        }
        return null;
    }
}
