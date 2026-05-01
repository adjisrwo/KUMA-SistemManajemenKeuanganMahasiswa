package service;

import database.DatabaseConnection;
import model.User;

import java.sql.*;

public class UserService {

    public static User register(String nama, String email, String password) throws Exception {
        if (nama == null || nama.isBlank())    throw new Exception("Nama tidak boleh kosong.");
        if (email == null || email.isBlank())  throw new Exception("Email tidak boleh kosong.");
        if (!email.contains("@"))              throw new Exception("Format email tidak valid.");
        if (password == null || password.length() < 6)
            throw new Exception("Password minimal 6 karakter.");

        Connection conn = DatabaseConnection.getConnection();

        try (PreparedStatement ps = conn.prepareStatement(
                "SELECT id FROM users WHERE LOWER(email) = LOWER(?)")) {
            ps.setString(1, email.trim());
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) throw new Exception("Email sudah terdaftar. Silakan login.");
            }
        }

        try (PreparedStatement ps = conn.prepareStatement(
                "INSERT INTO users (nama, email, password) VALUES (?, ?, ?)",
                Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, nama.trim());
            ps.setString(2, email.trim().toLowerCase());
            ps.setString(3, password);
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    return new User(keys.getInt(1), nama.trim(),
                                    email.trim().toLowerCase(), password, null);
                }
            }
        }
        throw new Exception("Gagal membuat akun.");
    }

    public static User login(String email, String password) throws Exception {
        if (email == null || email.isBlank())   throw new Exception("Email tidak boleh kosong.");
        if (password == null || password.isBlank()) throw new Exception("Password tidak boleh kosong.");

        Connection conn = DatabaseConnection.getConnection();
        try (PreparedStatement ps = conn.prepareStatement(
                "SELECT id, nama, email, password, photo_path FROM users WHERE LOWER(email) = LOWER(?)")) {
            ps.setString(1, email.trim());
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) throw new Exception("Email tidak ditemukan.");
                if (!rs.getString("password").equals(password))
                    throw new Exception("Password salah.");
                return new User(
                    rs.getInt("id"),
                    rs.getString("nama"),
                    rs.getString("email"),
                    rs.getString("password"),
                    rs.getString("photo_path")
                );
            }
        }
    }

    public static void updateNama(int userId, String namaBaru) throws Exception {
        if (namaBaru == null || namaBaru.isBlank()) throw new Exception("Nama tidak boleh kosong.");
        Connection conn = DatabaseConnection.getConnection();
        try (PreparedStatement ps = conn.prepareStatement(
                "UPDATE users SET nama = ? WHERE id = ?")) {
            ps.setString(1, namaBaru.trim());
            ps.setInt(2, userId);
            ps.executeUpdate();
        }
    }

    public static void updatePassword(int userId, String oldPw, String newPw) throws Exception {
        if (newPw == null || newPw.length() < 6)
            throw new Exception("Password baru minimal 6 karakter.");
        Connection conn = DatabaseConnection.getConnection();
        try (PreparedStatement ps = conn.prepareStatement(
                "SELECT password FROM users WHERE id = ?")) {
            ps.setInt(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) throw new Exception("User tidak ditemukan.");
                if (!rs.getString("password").equals(oldPw))
                    throw new Exception("Password lama salah.");
            }
        }
        try (PreparedStatement ps = conn.prepareStatement(
                "UPDATE users SET password = ? WHERE id = ?")) {
            ps.setString(1, newPw);
            ps.setInt(2, userId);
            ps.executeUpdate();
        }
    }

    /** Simpan path foto profil ke database */
    public static void updatePhotoPath(int userId, String photoPath) throws Exception {
        Connection conn = DatabaseConnection.getConnection();
        try (PreparedStatement ps = conn.prepareStatement(
                "UPDATE users SET photo_path = ? WHERE id = ?")) {
            ps.setString(1, photoPath == null ? "" : photoPath.trim());
            ps.setInt(2, userId);
            ps.executeUpdate();
        }
    }
}