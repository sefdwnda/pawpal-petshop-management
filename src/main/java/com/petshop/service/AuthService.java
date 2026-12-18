package com.petshop.service;

import com.petshop.dao.PenggunaDAO;
import com.petshop.model.Pengguna;
import com.petshop.util.PasswordUtil;

public class AuthService {

    private final PenggunaDAO penggunaDAO = new PenggunaDAO();

    public Pengguna login(String username, String password) throws Exception {
        if (username == null || username.isBlank() || password == null || password.isBlank()) {
            throw new Exception("Username dan password wajib diisi!");
        }

        Pengguna user = penggunaDAO.findByUsername(username.trim());
        if (user == null) {
            throw new Exception("Username tidak ditemukan!");
        }

        if (!PasswordUtil.verifyPassword(password, user.getPassword())) {
            throw new Exception("Password salah!");
        }

        return user;
    }
}
