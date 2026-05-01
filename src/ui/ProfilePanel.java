package ui;

import model.User;
import service.UserService;
import theme.Theme;
import ui.components.AvatarPanel;
import ui.components.KumaCard;
import ui.components.ToastNotification;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.filechooser.FileNameExtensionFilter;
import java.awt.*;

/**
 * Panel profil user.
 *
 * Enhancement v3:
 * - Foto profil menggunakan AvatarPanel (lingkaran, auto-crop)
 * - Path foto disimpan ke database via UserService.updatePhotoPath()
 * - Avatar sidebar di DashboardFrame otomatis terupdate
 * - Nama dipropagasi ke DashboardFrame title
 * - Gunakan Toast daripada JOptionPane untuk feedback ringan
 */
public class ProfilePanel extends JPanel {

    private final User           user;
    private final DashboardFrame frame;

    private JTextField     tfNama;
    private JPasswordField tfOldPass, tfNewPass, tfNewPass2;
    private AvatarPanel    avatarPanel;
    private JLabel         lblNamaDisplay;
    private JLabel         lblFotoPath;

    public ProfilePanel(User user, DashboardFrame frame) {
        this.user  = user;
        this.frame = frame;

        setLayout(new BorderLayout());
        setBackground(Theme.BG);

        add(buildHeader(), BorderLayout.NORTH);
        add(Theme.scrollPane(buildContent()), BorderLayout.CENTER);
    }

    // ─────────────────────────────────────────────────────────────────────
    private JPanel buildHeader() {
        JPanel p = new JPanel(new BorderLayout());
        p.setBackground(Theme.BG);
        p.setBorder(new EmptyBorder(26, 32, 10, 32));

        JLabel title = new JLabel("Profil Saya");
        title.setFont(Theme.H1);
        title.setForeground(Theme.TEXT);

        JLabel sub = Theme.muted("Kelola informasi akun dan foto profil kamu");
        p.add(title, BorderLayout.NORTH);
        p.add(sub,   BorderLayout.SOUTH);
        return p;
    }

    private JPanel buildContent() {
        JPanel content = new JPanel();
        content.setBackground(Theme.BG);
        content.setLayout(new BoxLayout(content, BoxLayout.Y_AXIS));
        content.setBorder(new EmptyBorder(4, 32, 32, 32));

        // Card 1: Info + Foto
        JPanel infoCard = buildInfoCard();
        infoCard.setAlignmentX(Component.LEFT_ALIGNMENT);
        infoCard.setMaximumSize(new Dimension(520, Integer.MAX_VALUE));
        content.add(infoCard);
        content.add(Box.createVerticalStrut(18));

        // Card 2: Ubah nama
        JPanel namaCard = buildNamaCard();
        namaCard.setAlignmentX(Component.LEFT_ALIGNMENT);
        namaCard.setMaximumSize(new Dimension(520, Integer.MAX_VALUE));
        content.add(namaCard);
        content.add(Box.createVerticalStrut(18));

        // Card 3: Ganti password
        JPanel passCard = buildPassCard();
        passCard.setAlignmentX(Component.LEFT_ALIGNMENT);
        passCard.setMaximumSize(new Dimension(520, Integer.MAX_VALUE));
        content.add(passCard);
        content.add(Box.createVerticalStrut(28));

        // Logout
        JButton btnLogout = Theme.dangerButton("  Keluar dari Akun");
        btnLogout.setAlignmentX(Component.LEFT_ALIGNMENT);
        btnLogout.addActionListener(e -> confirmLogout());
        content.add(btnLogout);

        return content;
    }

    // ── Card 1: Avatar + Info ────────────────────────────────────────────
    private JPanel buildInfoCard() {
        JPanel p = new JPanel();
        p.setBackground(Theme.CARD);
        p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
        p.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(Theme.BORDER),
            new EmptyBorder(22, 24, 22, 24)));

        // Avatar besar
        avatarPanel = new AvatarPanel(user.getInitial(), user.getPhotoPath(), 80);
        avatarPanel.setAlignmentX(Component.LEFT_ALIGNMENT);

        // Tombol upload
        JButton btnUpload = Theme.softButton("  Ganti Foto Profil");
        btnUpload.setAlignmentX(Component.LEFT_ALIGNMENT);
        btnUpload.setToolTipText("Pilih file JPG atau PNG dari komputer kamu");
        btnUpload.addActionListener(e -> choosePhoto());

        // Path foto saat ini
        lblFotoPath = Theme.muted(user.hasPhoto() ? shortPath(user.getPhotoPath()) : "Belum ada foto");
        lblFotoPath.setFont(Theme.SMALL);
        lblFotoPath.setAlignmentX(Component.LEFT_ALIGNMENT);

        // Nama + email
        lblNamaDisplay = new JLabel(user.getNama());
        lblNamaDisplay.setFont(Theme.H2);
        lblNamaDisplay.setForeground(Theme.TEXT);
        lblNamaDisplay.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel lblEmail = Theme.muted(user.getEmail());
        lblEmail.setAlignmentX(Component.LEFT_ALIGNMENT);

        p.add(avatarPanel);
        p.add(Box.createVerticalStrut(12));
        p.add(btnUpload);
        p.add(Box.createVerticalStrut(4));
        p.add(lblFotoPath);
        p.add(Box.createVerticalStrut(18));
        p.add(Theme.hSep());
        p.add(Box.createVerticalStrut(14));
        p.add(lblNamaDisplay);
        p.add(Box.createVerticalStrut(4));
        p.add(lblEmail);
        return p;
    }

    // ── Card 2: Ubah Nama ─────────────────────────────────────────────────
    private JPanel buildNamaCard() {
        JPanel p = new JPanel();
        p.setBackground(Theme.CARD);
        p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
        p.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(Theme.BORDER),
            new EmptyBorder(20, 24, 20, 24)));

        JLabel title = new JLabel("Ubah Nama Tampilan");
        title.setFont(Theme.H3);
        title.setForeground(Theme.TEXT);
        title.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel hint = Theme.muted("Nama ini akan ditampilkan di sidebar dan dashboard");
        hint.setAlignmentX(Component.LEFT_ALIGNMENT);

        tfNama = Theme.inputField();
        tfNama.setText(user.getNama());
        tfNama.setMaximumSize(new Dimension(Integer.MAX_VALUE, 44));
        tfNama.setAlignmentX(Component.LEFT_ALIGNMENT);
        tfNama.addActionListener(e -> saveNama());

        JButton btnSave = Theme.primaryButton("Simpan Nama");
        btnSave.setAlignmentX(Component.LEFT_ALIGNMENT);
        btnSave.addActionListener(e -> saveNama());

        p.add(title);
        p.add(Box.createVerticalStrut(4));
        p.add(hint);
        p.add(Box.createVerticalStrut(14));
        p.add(tfNama);
        p.add(Box.createVerticalStrut(14));
        p.add(btnSave);
        return p;
    }

    // ── Card 3: Ganti Password ────────────────────────────────────────────
    private JPanel buildPassCard() {
        JPanel p = new JPanel();
        p.setBackground(Theme.CARD);
        p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
        p.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(Theme.BORDER),
            new EmptyBorder(20, 24, 20, 24)));

        JLabel title = new JLabel("Ganti Password");
        title.setFont(Theme.H3);
        title.setForeground(Theme.TEXT);
        title.setAlignmentX(Component.LEFT_ALIGNMENT);

        tfOldPass  = styledPassField();
        tfNewPass  = styledPassField();
        tfNewPass2 = styledPassField();

        JButton btnSave = Theme.softButton("Perbarui Password");
        btnSave.setAlignmentX(Component.LEFT_ALIGNMENT);
        btnSave.addActionListener(e -> savePassword());

        addField(p, title, null);
        p.add(Box.createVerticalStrut(14));
        addField(p, Theme.label("Password Saat Ini"), tfOldPass);
        p.add(Box.createVerticalStrut(10));
        addField(p, Theme.label("Password Baru  (min. 6 karakter)"), tfNewPass);
        p.add(Box.createVerticalStrut(10));
        addField(p, Theme.label("Konfirmasi Password Baru"), tfNewPass2);
        p.add(Box.createVerticalStrut(16));
        p.add(btnSave);
        return p;
    }

    // ─────────────────────────────────────────────────────────────────────
    //  ACTIONS
    // ─────────────────────────────────────────────────────────────────────
    private void choosePhoto() {
        JFileChooser chooser = new JFileChooser();
        chooser.setDialogTitle("Pilih Foto Profil");
        chooser.setFileFilter(new FileNameExtensionFilter("Gambar (JPG, PNG)", "jpg", "jpeg", "png"));

        if (chooser.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
            String path = chooser.getSelectedFile().getAbsolutePath();
            try {
                UserService.updatePhotoPath(user.getId(), path);
                user.setPhotoPath(path);

                // Update UI
                avatarPanel.updatePhoto(path);
                lblFotoPath.setText(shortPath(path));
                frame.updateSidebarUser();

                frame.showToast("Foto profil berhasil diperbarui!", ToastNotification.Type.SUCCESS);
            } catch (Exception ex) {
                frame.showToast("Gagal simpan foto: " + ex.getMessage(), ToastNotification.Type.ERROR);
            }
        }
    }

    private void saveNama() {
        String newName = tfNama.getText().trim();
        if (newName.isEmpty()) {
            frame.showToast("Nama tidak boleh kosong", ToastNotification.Type.WARNING);
            return;
        }
        try {
            UserService.updateNama(user.getId(), newName);
            user.setNama(newName);
            lblNamaDisplay.setText(newName);
            frame.updateSidebarUser();
            frame.showToast("Nama berhasil diubah!", ToastNotification.Type.SUCCESS);
        } catch (Exception ex) {
            frame.showToast("Gagal: " + ex.getMessage(), ToastNotification.Type.ERROR);
        }
    }

    private void savePassword() {
        String oldPw = new String(tfOldPass.getPassword());
        String newPw = new String(tfNewPass.getPassword());
        String cfm   = new String(tfNewPass2.getPassword());

        if (!newPw.equals(cfm)) {
            frame.showToast("Password baru tidak cocok", ToastNotification.Type.WARNING);
            return;
        }
        try {
            UserService.updatePassword(user.getId(), oldPw, newPw);
            tfOldPass.setText(""); tfNewPass.setText(""); tfNewPass2.setText("");
            frame.showToast("Password berhasil diubah!", ToastNotification.Type.SUCCESS);
        } catch (Exception ex) {
            frame.showToast("Gagal: " + ex.getMessage(), ToastNotification.Type.ERROR);
        }
    }

    private void confirmLogout() {
        int opt = JOptionPane.showConfirmDialog(this,
            "Yakin ingin keluar dari akun ini?", "Konfirmasi Logout",
            JOptionPane.YES_NO_OPTION, JOptionPane.QUESTION_MESSAGE);
        if (opt == JOptionPane.YES_OPTION) frame.logout();
    }

    // ─────────────────────────────────────────────────────────────────────
    //  HELPER
    // ─────────────────────────────────────────────────────────────────────
    private JPasswordField styledPassField() {
        JPasswordField pf = Theme.passwordField();
        pf.setMaximumSize(new Dimension(Integer.MAX_VALUE, 44));
        pf.setAlignmentX(Component.LEFT_ALIGNMENT);
        return pf;
    }

    private void addField(JPanel p, JLabel label, JComponent field) {
        label.setAlignmentX(Component.LEFT_ALIGNMENT);
        p.add(label);
        if (field != null) {
            p.add(Box.createVerticalStrut(6));
            p.add(field);
        }
    }

    private String shortPath(String path) {
        if (path == null || path.isBlank()) return "Belum ada foto";
        java.io.File f = new java.io.File(path);
        return f.getName();
    }
}