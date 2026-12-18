package com.petshop.dao;

import com.petshop.config.KoneksiDB;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class AuthDAO {

    public String[] loginDanCatatLog(String username, String password) throws SQLException {
        String sqlCek = "SELECT username, full_name FROM users WHERE username = ? AND password = ?";
        try (Connection conn = KoneksiDB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sqlCek)) {
            ps.setString(1, username);
            ps.setString(2, password);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    String uname = rs.getString("username");
                    String fullName = rs.getString("full_name");
                    String waktuLogin = LocalDateTime.now()
                            .format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));

                    String sqlLog = "INSERT INTO log_akses(username, full_name, waktu_login) VALUES(?, ?, ?)";
                    try (PreparedStatement psLog = conn.prepareStatement(sqlLog)) {
                        psLog.setString(1, uname);
                        psLog.setString(2, fullName);
                        psLog.setString(3, waktuLogin);
                        psLog.executeUpdate();
                    }

                    return new String[]{uname, fullName, waktuLogin};
                }
            }
        }
        return null;
    }
}
