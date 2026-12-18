package com.petshop.config;

import com.petshop.util.PasswordUtil;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

public final class KoneksiDB {

    private static final String URL = "jdbc:sqlite:main.db";

    private KoneksiDB() {
    }

    public static Connection getConnection() throws SQLException {
        Connection c = DriverManager.getConnection(URL);
        try (Statement s = c.createStatement()) {
            s.execute("PRAGMA foreign_keys = ON");
        }
        return c;
    }

    public static void initialize() throws SQLException {
        try (Connection c = getConnection(); Statement s = c.createStatement()) {
            s.executeUpdate("CREATE TABLE IF NOT EXISTS products(id INTEGER PRIMARY KEY AUTOINCREMENT, name TEXT NOT NULL, category TEXT NOT NULL, price INTEGER NOT NULL, stock INTEGER NOT NULL, min_stock INTEGER NOT NULL DEFAULT 5, image TEXT, cost_price INTEGER DEFAULT 0)");
            s.executeUpdate("CREATE TABLE IF NOT EXISTS members(id INTEGER PRIMARY KEY AUTOINCREMENT, name TEXT NOT NULL, phone TEXT UNIQUE, pet_name TEXT, points INTEGER NOT NULL DEFAULT 0, created_at TEXT DEFAULT CURRENT_TIMESTAMP)");
            s.executeUpdate("CREATE TABLE IF NOT EXISTS sales(id INTEGER PRIMARY KEY AUTOINCREMENT, member_id INTEGER, subtotal INTEGER NOT NULL, discount_amount INTEGER DEFAULT 0, points_earned INTEGER NOT NULL DEFAULT 0, payment_method TEXT NOT NULL DEFAULT 'Tunai', payment_status TEXT NOT NULL DEFAULT 'Lunas', created_at TEXT DEFAULT CURRENT_TIMESTAMP, FOREIGN KEY(member_id) REFERENCES members(id))");
            s.executeUpdate("CREATE TABLE IF NOT EXISTS sale_items(id INTEGER PRIMARY KEY AUTOINCREMENT, sale_id INTEGER NOT NULL, product_id INTEGER NOT NULL, product_name TEXT NOT NULL, qty INTEGER NOT NULL, price INTEGER NOT NULL, line_total INTEGER NOT NULL, FOREIGN KEY(sale_id) REFERENCES sales(id), FOREIGN KEY(product_id) REFERENCES products(id))");
            s.executeUpdate("CREATE TABLE IF NOT EXISTS service_bookings(id INTEGER PRIMARY KEY AUTOINCREMENT, customer_name TEXT NOT NULL, pet_name TEXT NOT NULL, service_type TEXT NOT NULL, service_date TEXT NOT NULL, price INTEGER NOT NULL DEFAULT 0, status TEXT NOT NULL DEFAULT 'Dijadwalkan', notes TEXT, sale_id INTEGER, pet_id INTEGER, created_at TEXT DEFAULT CURRENT_TIMESTAMP)");
            s.executeUpdate("CREATE TABLE IF NOT EXISTS care_records(id INTEGER PRIMARY KEY AUTOINCREMENT, customer_name TEXT NOT NULL, pet_name TEXT NOT NULL, care_type TEXT NOT NULL, care_date TEXT NOT NULL, next_date TEXT, notes TEXT, status TEXT NOT NULL DEFAULT 'Selesai', created_at TEXT DEFAULT CURRENT_TIMESTAMP)");
            s.executeUpdate("CREATE TABLE IF NOT EXISTS users(id INTEGER PRIMARY KEY AUTOINCREMENT, username TEXT UNIQUE NOT NULL, password TEXT NOT NULL, full_name TEXT NOT NULL, created_at TEXT DEFAULT CURRENT_TIMESTAMP)");
            s.executeUpdate("CREATE TABLE IF NOT EXISTS owners(id INTEGER PRIMARY KEY AUTOINCREMENT, name TEXT NOT NULL, phone TEXT, email TEXT, address TEXT, created_at TEXT DEFAULT CURRENT_TIMESTAMP)");
            s.executeUpdate("CREATE TABLE IF NOT EXISTS pets(id INTEGER PRIMARY KEY AUTOINCREMENT, owner_id INTEGER, name TEXT NOT NULL, species TEXT NOT NULL, breed TEXT, age TEXT, gender TEXT, notes TEXT, FOREIGN KEY(owner_id) REFERENCES owners(id) ON DELETE SET NULL)");
            s.executeUpdate("CREATE TABLE IF NOT EXISTS rewards(id INTEGER PRIMARY KEY AUTOINCREMENT, name TEXT NOT NULL, description TEXT, points_cost INTEGER NOT NULL, stock INTEGER NOT NULL DEFAULT 0)");
            s.executeUpdate("CREATE TABLE IF NOT EXISTS reward_redemptions(id INTEGER PRIMARY KEY AUTOINCREMENT, member_id INTEGER NOT NULL, reward_id INTEGER NOT NULL, points_spent INTEGER NOT NULL, redeemed_at TEXT DEFAULT CURRENT_TIMESTAMP, FOREIGN KEY(member_id) REFERENCES members(id), FOREIGN KEY(reward_id) REFERENCES rewards(id))");
            s.executeUpdate("CREATE TABLE IF NOT EXISTS sale_services(id INTEGER PRIMARY KEY AUTOINCREMENT, sale_id INTEGER NOT NULL, booking_id INTEGER, service_name TEXT NOT NULL, pet_name TEXT, price INTEGER NOT NULL, FOREIGN KEY(sale_id) REFERENCES sales(id))");
            s.executeUpdate("CREATE TABLE IF NOT EXISTS discounts (id INTEGER PRIMARY KEY AUTOINCREMENT, name TEXT NOT NULL, period_type TEXT NOT NULL, percentage REAL NOT NULL, start_date TEXT NOT NULL, end_date TEXT NOT NULL)");
            s.executeUpdate("CREATE TABLE IF NOT EXISTS stock_purchases (id INTEGER PRIMARY KEY AUTOINCREMENT, product_id INTEGER NOT NULL, supplier_name TEXT NOT NULL, qty INTEGER NOT NULL, unit_cost INTEGER NOT NULL, purchase_date TEXT NOT NULL, FOREIGN KEY(product_id) REFERENCES products(id))");
            s.executeUpdate("CREATE TABLE IF NOT EXISTS log_akses(id INTEGER PRIMARY KEY AUTOINCREMENT, username TEXT NOT NULL, full_name TEXT, waktu_login TEXT NOT NULL)");

            // --- TAMBAHAN PERTEMUAN 14: Tabel pengguna & akun bawaan ter-hash ---
            s.executeUpdate("CREATE TABLE IF NOT EXISTS pengguna(id INTEGER PRIMARY KEY AUTOINCREMENT, username TEXT UNIQUE NOT NULL, password TEXT NOT NULL, nama_lengkap TEXT NOT NULL, role TEXT NOT NULL CHECK(role IN ('admin', 'kasir')))");
            try (PreparedStatement ps = c.prepareStatement(
                    "INSERT OR IGNORE INTO pengguna (username, password, nama_lengkap, role) VALUES (?, ?, ?, ?)")) {
                ps.setString(1, "admin");
                ps.setString(2, PasswordUtil.hashPassword("admin123"));
                ps.setString(3, "Administrator PawPal");
                ps.setString(4, "admin");
                ps.executeUpdate();

                ps.setString(1, "kasir");
                ps.setString(2, PasswordUtil.hashPassword("kasir123"));
                ps.setString(3, "Kasir PawPal");
                ps.setString(4, "kasir");
                ps.executeUpdate();
            }

            try (ResultSet r = s.executeQuery("SELECT COUNT(*) FROM users")) {
                if (r.next() && r.getInt(1) == 0) {
                    s.executeUpdate("INSERT INTO users(username,password,full_name) VALUES('admin','admin123','Administrator PawPal')");
                }
            }
        }
    }
}
