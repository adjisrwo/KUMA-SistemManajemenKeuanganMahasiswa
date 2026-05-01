package database;

import java.sql.*;

/**
 * Singleton koneksi SQLite.
 * Auto-migrate: tambah kolom baru jika belum ada.
 */
public class DatabaseConnection {

    private static final String DB_PATH = "data/kuma.db";
    private static final String URL     = "jdbc:sqlite:" + DB_PATH;
    private static Connection connection = null;

    private DatabaseConnection() {}

    public static Connection getConnection() throws SQLException {
        if (connection == null || connection.isClosed()) {
            try {
                Class.forName("org.sqlite.JDBC");
                java.io.File dir = new java.io.File("data");
                if (!dir.exists()) dir.mkdirs();

                connection = DriverManager.getConnection(URL);
                connection.setAutoCommit(true);

                try (Statement st = connection.createStatement()) {
                    st.execute("PRAGMA foreign_keys = ON");
                    st.execute("PRAGMA journal_mode = WAL");
                }
                System.out.println("[DB] Koneksi berhasil: " + DB_PATH);
            } catch (ClassNotFoundException e) {
                throw new SQLException(
                    "SQLite JDBC driver tidak ditemukan.\n" +
                    "Download: https://github.com/xerial/sqlite-jdbc/releases\n\n" +
                    e.getMessage());
            }
        }
        return connection;
    }

    public static void close() {
        try {
            if (connection != null && !connection.isClosed()) {
                connection.close();
                connection = null;
                System.out.println("[DB] Koneksi ditutup.");
            }
        } catch (SQLException e) {
            System.err.println("[DB] Gagal menutup: " + e.getMessage());
        }
    }

    public static void initTables() throws SQLException {
        Connection conn = getConnection();
        try (Statement st = conn.createStatement()) {

            // Tabel users
            st.execute("""
                CREATE TABLE IF NOT EXISTS users (
                    id         INTEGER PRIMARY KEY AUTOINCREMENT,
                    nama       TEXT    NOT NULL,
                    email      TEXT    NOT NULL UNIQUE,
                    password   TEXT    NOT NULL,
                    photo_path TEXT    DEFAULT '',
                    created_at TEXT    DEFAULT (datetime('now','localtime'))
                )
            """);

            // Tabel transaksi
            st.execute("""
                CREATE TABLE IF NOT EXISTS transaksi (
                    id         INTEGER PRIMARY KEY AUTOINCREMENT,
                    user_id    INTEGER NOT NULL,
                    tipe       TEXT    NOT NULL CHECK(tipe IN ('pemasukan','pengeluaran')),
                    kategori   TEXT    NOT NULL DEFAULT 'Lainnya',
                    nominal    INTEGER NOT NULL CHECK(nominal > 0),
                    tanggal    TEXT    NOT NULL,
                    catatan    TEXT    DEFAULT '',
                    created_at TEXT    DEFAULT (datetime('now','localtime')),
                    FOREIGN KEY (user_id) REFERENCES users(id)
                )
            """);

            // Migrasi: tambah photo_path jika belum ada (untuk DB lama)
            migrateAddColumn(conn, "users", "photo_path", "TEXT DEFAULT ''");

            System.out.println("[DB] Tabel siap.");
        }
    }

    /** Safe migration: tambah kolom baru ke tabel existing tanpa error */
    private static void migrateAddColumn(Connection conn, String table,
                                          String column, String definition) {
        try (Statement st = conn.createStatement()) {
            st.execute("ALTER TABLE " + table + " ADD COLUMN " + column + " " + definition);
            System.out.println("[DB] Migrasi: kolom '" + column + "' ditambahkan ke '" + table + "'");
        } catch (SQLException e) {
            // Kolom sudah ada – abaikan
            if (!e.getMessage().toLowerCase().contains("duplicate column")) {
                System.out.println("[DB] Kolom '" + column + "' sudah ada, skip migrasi.");
            }
        }
    }
}