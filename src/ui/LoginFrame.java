package ui;

import model.User;
import service.UserService;
import theme.Theme;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

public class LoginFrame extends JFrame {

    private final CardLayout cardLayout = new CardLayout();
    private final JPanel cardPanel = new JPanel(cardLayout);

    // Login fields
    private JTextField loginEmail;
    private JPasswordField loginPass;
    private JLabel loginErr;

    // Register fields
    private JTextField regNama;
    private JTextField regEmail;
    private JPasswordField regPass;
    private JPasswordField regPassConfirm;
    private JLabel regErr;

    public LoginFrame() {
        Theme.applyGlobalUI();

        setTitle("KUMA – Keuangan Mahasiswa");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(920, 580);
        setMinimumSize(new Dimension(760, 520));
        setLocationRelativeTo(null);
        setResizable(true);

        setContentPane(buildRoot());
        cardLayout.show(cardPanel, "login");
    }

    private JPanel buildRoot() {
        JPanel root = new JPanel(new BorderLayout());

        // ===== LEFT PANEL =====
        JPanel leftPanel = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);

                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                        RenderingHints.VALUE_ANTIALIAS_ON);

                GradientPaint gp = new GradientPaint(
                        0, 0, new Color(79, 70, 229),
                        getWidth(), getHeight(), new Color(168, 85, 247)
                );

                g2.setPaint(gp);
                g2.fillRect(0, 0, getWidth(), getHeight());

                g2.dispose();
            }
        };

        leftPanel.setPreferredSize(new Dimension(340, 0));
        leftPanel.setLayout(new GridBagLayout());

        JPanel brandBox = new JPanel();
        brandBox.setOpaque(false);
        brandBox.setLayout(new BoxLayout(brandBox, BoxLayout.Y_AXIS));

        // Logo Vector
        ImageIcon logoIcon = new ImageIcon(getClass().getResource("/assets/icons/logo.png"));
        Image scaledLogo = logoIcon.getImage().getScaledInstance(90, 90, Image.SCALE_SMOOTH);

        JLabel logo = new JLabel(new ImageIcon(scaledLogo));
        logo.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel appName = new JLabel("KUMA");
        appName.setForeground(Color.WHITE);
        appName.setFont(new Font("Segoe UI", Font.BOLD, 38));
        appName.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel tagline = new JLabel(
                "<html><center>Keuangan Mahasiswa<br>Catat Cepat, Lihat Kondisi Uang ✨</center></html>"
        );
        tagline.setForeground(new Color(230, 230, 255));
        tagline.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        tagline.setHorizontalAlignment(SwingConstants.CENTER);
        tagline.setAlignmentX(Component.CENTER_ALIGNMENT);

        brandBox.add(logo);
        brandBox.add(Box.createVerticalStrut(14));
        brandBox.add(appName);
        brandBox.add(Box.createVerticalStrut(8));
        brandBox.add(tagline);

        leftPanel.add(brandBox);

        // ===== RIGHT FORM =====
        cardPanel.setBackground(Color.WHITE);
        cardPanel.add(buildLoginPanel(), "login");
        cardPanel.add(buildRegisterPanel(), "register");

        root.add(leftPanel, BorderLayout.WEST);
        root.add(cardPanel, BorderLayout.CENTER);

        return root;
    }

    // =====================================================
    // LOGIN PANEL
    // =====================================================
    private JPanel buildLoginPanel() {
        JPanel p = new JPanel(new GridBagLayout());
        p.setBackground(Color.WHITE);
        p.setBorder(new EmptyBorder(40, 48, 40, 48));

        JPanel form = new JPanel();
        form.setOpaque(false);
        form.setLayout(new BoxLayout(form, BoxLayout.Y_AXIS));
        form.setMaximumSize(new Dimension(360, Integer.MAX_VALUE));

        JLabel title;

java.net.URL waveUrl = getClass().getResource("/assets/icons/wave.png");

if (waveUrl != null) {

    ImageIcon welcomeIcon = new ImageIcon(waveUrl);

    Image scaled = welcomeIcon.getImage().getScaledInstance(
            28,
            28,
            Image.SCALE_SMOOTH
    );

    title = new JLabel("Welcome Back", new ImageIcon(scaled), JLabel.LEFT);

} else {

    title = new JLabel("👋 Welcome Back");
}

title.setIconTextGap(10);
title.setFont(new Font("Segoe UI", Font.BOLD, 34));
title.setForeground(new Color(17, 24, 39));

        JLabel sub = Theme.muted("Masuk ke akun KUMA kamu");

        loginEmail = Theme.inputField();
        loginEmail.setMaximumSize(new Dimension(Integer.MAX_VALUE, 46));

        loginPass = Theme.passwordField();
        loginPass.setMaximumSize(new Dimension(Integer.MAX_VALUE, 46));
        loginPass.addActionListener(e -> doLogin());

        JButton btnLogin = Theme.primaryButton("Masuk →");
        btnLogin.setMaximumSize(new Dimension(Integer.MAX_VALUE, 48));
        btnLogin.addActionListener(e -> doLogin());

        loginErr = new JLabel(" ");
        loginErr.setForeground(Theme.DANGER);
        loginErr.setFont(Theme.SMALL);

        JPanel switchRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        switchRow.setOpaque(false);

        JLabel q = Theme.muted("Belum punya akun? ");

        JButton toRegister = new JButton("Daftar Sekarang");
        toRegister.setForeground(new Color(99, 102, 241));
        toRegister.setFont(new Font("Segoe UI", Font.BOLD, 13));
        toRegister.setBorderPainted(false);
        toRegister.setContentAreaFilled(false);
        toRegister.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        toRegister.addActionListener(e -> cardLayout.show(cardPanel, "register"));

        switchRow.add(q);
        switchRow.add(toRegister);

        form.add(title);
        form.add(Box.createVerticalStrut(8));
        form.add(sub);
        form.add(Box.createVerticalStrut(28));

        form.add(Theme.label("Email"));
        form.add(Box.createVerticalStrut(6));
        form.add(loginEmail);

        form.add(Box.createVerticalStrut(14));
        form.add(Theme.label("Password"));
        form.add(Box.createVerticalStrut(6));
        form.add(loginPass);

        form.add(Box.createVerticalStrut(6));
        form.add(loginErr);

        form.add(Box.createVerticalStrut(16));
        form.add(btnLogin);

        form.add(Box.createVerticalStrut(18));
        form.add(switchRow);

        p.add(form);
        return p;
    }

    // =====================================================
    // REGISTER PANEL
    // =====================================================
    private JPanel buildRegisterPanel() {
        JPanel p = new JPanel(new GridBagLayout());
        p.setBackground(Color.WHITE);
        p.setBorder(new EmptyBorder(40, 48, 40, 48));

        JPanel form = new JPanel();
        form.setOpaque(false);
        form.setLayout(new BoxLayout(form, BoxLayout.Y_AXIS));
        form.setMaximumSize(new Dimension(360, Integer.MAX_VALUE));

        JLabel title = new JLabel("Buat Akun Baru ✨");
        title.setFont(Theme.H1);
        title.setForeground(Theme.TEXT);

        JLabel sub = Theme.muted("Gratis dan cepat, tanpa drama administrasi manusia.");

        regNama = Theme.inputField();
        regNama.setMaximumSize(new Dimension(Integer.MAX_VALUE, 46));

        regEmail = Theme.inputField();
        regEmail.setMaximumSize(new Dimension(Integer.MAX_VALUE, 46));

        regPass = Theme.passwordField();
        regPass.setMaximumSize(new Dimension(Integer.MAX_VALUE, 46));

        regPassConfirm = Theme.passwordField();
        regPassConfirm.setMaximumSize(new Dimension(Integer.MAX_VALUE, 46));
        regPassConfirm.addActionListener(e -> doRegister());

        JButton btnReg = Theme.primaryButton("Daftar →");
        btnReg.setMaximumSize(new Dimension(Integer.MAX_VALUE, 48));
        btnReg.addActionListener(e -> doRegister());

        regErr = new JLabel(" ");
        regErr.setForeground(Theme.DANGER);
        regErr.setFont(Theme.SMALL);

        JButton toLogin = new JButton("Sudah punya akun? Masuk");
        toLogin.setForeground(new Color(99, 102, 241));
        toLogin.setFont(new Font("Segoe UI", Font.BOLD, 13));
        toLogin.setBorderPainted(false);
        toLogin.setContentAreaFilled(false);
        toLogin.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        toLogin.addActionListener(e -> cardLayout.show(cardPanel, "login"));

        form.add(title);
        form.add(Box.createVerticalStrut(6));
        form.add(sub);
        form.add(Box.createVerticalStrut(24));

        form.add(Theme.label("Nama Lengkap"));
        form.add(Box.createVerticalStrut(6));
        form.add(regNama);

        form.add(Box.createVerticalStrut(12));
        form.add(Theme.label("Email"));
        form.add(Box.createVerticalStrut(6));
        form.add(regEmail);

        form.add(Box.createVerticalStrut(12));
        form.add(Theme.label("Password"));
        form.add(Box.createVerticalStrut(6));
        form.add(regPass);

        form.add(Box.createVerticalStrut(12));
        form.add(Theme.label("Konfirmasi Password"));
        form.add(Box.createVerticalStrut(6));
        form.add(regPassConfirm);

        form.add(Box.createVerticalStrut(6));
        form.add(regErr);

        form.add(Box.createVerticalStrut(16));
        form.add(btnReg);

        form.add(Box.createVerticalStrut(18));
        form.add(toLogin);

        p.add(form);
        return p;
    }

    // =====================================================
    // LOGIN LOGIC
    // =====================================================
    private void doLogin() {
        loginErr.setText(" ");

        String email = loginEmail.getText().trim();
        String pass = new String(loginPass.getPassword());

        try {
            User user = UserService.login(email, pass);
            openDashboard(user);
        } catch (Exception ex) {
            loginErr.setText("⚠ " + ex.getMessage());
        }
    }

    private void doRegister() {
        regErr.setText(" ");

        String nama = regNama.getText().trim();
        String email = regEmail.getText().trim();
        String pass = new String(regPass.getPassword());
        String confirm = new String(regPassConfirm.getPassword());

        if (!pass.equals(confirm)) {
            regErr.setText("⚠ Password tidak cocok.");
            return;
        }

        try {
            User user = UserService.register(nama, email, pass);

            JOptionPane.showMessageDialog(
                    this,
                    "Akun berhasil dibuat untuk " + user.getNama(),
                    "Registrasi Berhasil",
                    JOptionPane.INFORMATION_MESSAGE
            );

            openDashboard(user);

        } catch (Exception ex) {
            regErr.setText("⚠ " + ex.getMessage());
        }
    }

    private void openDashboard(User user) {
        dispose();
        SwingUtilities.invokeLater(() -> new DashboardFrame(user).setVisible(true));
    }
}