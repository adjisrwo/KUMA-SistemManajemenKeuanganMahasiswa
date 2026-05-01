package service;

import database.DatabaseConnection;
import model.Rekap;
import model.Transaksi;

import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class TransaksiService {

    // Kategori yang tersedia
    public static final String[] KATEGORI_PEMASUKAN  = {
        "Uang Saku", "Beasiswa", "Kerja Part-Time", "Freelance", "Transfer", "Lainnya"
    };
    public static final String[] KATEGORI_PENGELUARAN = {
        "Makan & Minum", "Transportasi", "Kos / Sewa", "Belanja", "Hiburan",
        "Kesehatan", "Pendidikan", "Pulsa / Internet", "Nongkrong", "Lainnya"
    };

    /** Tambah transaksi baru */
    public static void tambah(int userId, String tipe, String kategori,
                              long nominal, LocalDate tanggal, String catatan) throws Exception {
        if (nominal <= 0)  throw new Exception("Nominal harus lebih dari 0.");
        if (tanggal == null) throw new Exception("Tanggal tidak boleh kosong.");

        Connection conn = DatabaseConnection.getConnection();
        try (PreparedStatement ps = conn.prepareStatement(
                "INSERT INTO transaksi (user_id, tipe, kategori, nominal, tanggal, catatan) " +
                "VALUES (?, ?, ?, ?, ?, ?)")) {
            ps.setInt(1, userId);
            ps.setString(2, tipe.toLowerCase());
            ps.setString(3, kategori);
            ps.setLong(4, nominal);
            ps.setString(5, tanggal.toString());
            ps.setString(6, catatan == null ? "" : catatan.trim());
            ps.executeUpdate();
        }
    }

    /** Ambil semua transaksi milik user, sorted tanggal desc */
    public static List<Transaksi> getAll(int userId) throws Exception {
        Connection conn = DatabaseConnection.getConnection();
        List<Transaksi> list = new ArrayList<>();
        try (PreparedStatement ps = conn.prepareStatement(
                "SELECT * FROM transaksi WHERE user_id = ? ORDER BY tanggal DESC, id DESC")) {
            ps.setInt(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(map(rs));
            }
        }
        return list;
    }

    /** Filter berdasarkan bulan */
    public static List<Transaksi> getByBulan(int userId, int tahun, int bulan) throws Exception {
        String from = LocalDate.of(tahun, bulan, 1).toString();
        String to   = LocalDate.of(tahun, bulan, 1).withDayOfMonth(
                LocalDate.of(tahun, bulan, 1).lengthOfMonth()).toString();

        Connection conn = DatabaseConnection.getConnection();
        List<Transaksi> list = new ArrayList<>();
        try (PreparedStatement ps = conn.prepareStatement(
                "SELECT * FROM transaksi WHERE user_id = ? AND tanggal BETWEEN ? AND ? " +
                "ORDER BY tanggal DESC, id DESC")) {
            ps.setInt(1, userId);
            ps.setString(2, from);
            ps.setString(3, to);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(map(rs));
            }
        }
        return list;
    }

    /** Rekap untuk rentang tanggal */
    public static Rekap rekapRange(int userId, LocalDate from, LocalDate to) throws Exception {
        Connection conn = DatabaseConnection.getConnection();
        long pemasukan = 0, pengeluaran = 0;
        try (PreparedStatement ps = conn.prepareStatement(
                "SELECT tipe, SUM(nominal) AS total FROM transaksi " +
                "WHERE user_id = ? AND tanggal BETWEEN ? AND ? GROUP BY tipe")) {
            ps.setInt(1, userId);
            ps.setString(2, from.toString());
            ps.setString(3, to.toString());
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    if ("pemasukan".equals(rs.getString("tipe")))
                        pemasukan = rs.getLong("total");
                    else
                        pengeluaran = rs.getLong("total");
                }
            }
        }
        return new Rekap(pemasukan, pengeluaran);
    }

    public static Rekap rekapBulanIni(int userId) throws Exception {
        LocalDate now = LocalDate.now();
        LocalDate from = now.withDayOfMonth(1);
        LocalDate to   = now.withDayOfMonth(now.lengthOfMonth());
        return rekapRange(userId, from, to);
    }

    /** Rekap per kategori pengeluaran bulan ini */
    public static List<Object[]> rekapKategoriBulanIni(int userId) throws Exception {
        LocalDate now = LocalDate.now();
        String from = now.withDayOfMonth(1).toString();
        String to   = now.withDayOfMonth(now.lengthOfMonth()).toString();

        Connection conn = DatabaseConnection.getConnection();
        List<Object[]> result = new ArrayList<>();
        try (PreparedStatement ps = conn.prepareStatement(
                "SELECT kategori, SUM(nominal) AS total FROM transaksi " +
                "WHERE user_id = ? AND tipe = 'pengeluaran' AND tanggal BETWEEN ? AND ? " +
                "GROUP BY kategori ORDER BY total DESC")) {
            ps.setInt(1, userId);
            ps.setString(2, from);
            ps.setString(3, to);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    result.add(new Object[]{ rs.getString("kategori"), rs.getLong("total") });
                }
            }
        }
        return result;
    }

    /** Hapus transaksi by id (hanya milik user bersangkutan) */
    public static boolean hapus(int id, int userId) throws Exception {
        Connection conn = DatabaseConnection.getConnection();
        try (PreparedStatement ps = conn.prepareStatement(
                "DELETE FROM transaksi WHERE id = ? AND user_id = ?")) {
            ps.setInt(1, id);
            ps.setInt(2, userId);
            return ps.executeUpdate() > 0;
        }
    }

    /** Update transaksi */
    public static boolean update(int id, int userId, String tipe, String kategori,
                                  long nominal, LocalDate tanggal, String catatan) throws Exception {
        if (nominal <= 0) throw new Exception("Nominal harus lebih dari 0.");
        Connection conn = DatabaseConnection.getConnection();
        try (PreparedStatement ps = conn.prepareStatement(
                "UPDATE transaksi SET tipe=?, kategori=?, nominal=?, tanggal=?, catatan=? " +
                "WHERE id=? AND user_id=?")) {
            ps.setString(1, tipe.toLowerCase());
            ps.setString(2, kategori);
            ps.setLong(3, nominal);
            ps.setString(4, tanggal.toString());
            ps.setString(5, catatan == null ? "" : catatan.trim());
            ps.setInt(6, id);
            ps.setInt(7, userId);
            return ps.executeUpdate() > 0;
        }
    }

    private static Transaksi map(ResultSet rs) throws SQLException {
        return new Transaksi(
                rs.getInt("id"),
                rs.getInt("user_id"),
                rs.getString("tipe"),
                rs.getString("kategori"),
                rs.getLong("nominal"),
                LocalDate.parse(rs.getString("tanggal")),
                rs.getString("catatan")
        );
    }
}