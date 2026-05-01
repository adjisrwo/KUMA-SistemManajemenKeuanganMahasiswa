package app;

import database.DatabaseConnection;
import theme.Theme;
import ui.LoginFrame;

import javax.swing.*;

public class Main {

    public static void main(String[] args) {

        // 1. Apply theme + global UI settings
        Theme.applyGlobalUI();

        // 2. Inisialisasi database dan tabel
        try {
            DatabaseConnection.initTables();
        } catch (Exception e) {
            // Tampilkan error yang lebih user-friendly jika driver tidak ada
            String msg = e.getMessage();
            JOptionPane.showMessageDialog(null,
                    "Gagal menginisialisasi database:\n\n" + msg +
                    "\n\nPastikan file sqlite-jdbc.jar sudah ditambahkan ke Libraries project.",
                    "Error Database", JOptionPane.ERROR_MESSAGE);
            System.exit(1);
        }

        // 3. Jalankan aplikasi
        SwingUtilities.invokeLater(() -> {
            LoginFrame login = new LoginFrame();
            login.setVisible(true);
        });

        // 4. Tutup DB saat aplikasi selesai
        Runtime.getRuntime().addShutdownHook(new Thread(DatabaseConnection::close));
    }
}