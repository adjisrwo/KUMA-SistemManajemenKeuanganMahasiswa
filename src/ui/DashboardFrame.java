package ui;

import model.Rekap;
import model.Transaksi;
import model.User;
import service.TransaksiService;
import theme.Theme;
import ui.components.AvatarPanel;
import ui.components.KumaTable;
import ui.components.StatCard;
import ui.components.SidebarButton;
import ui.components.ToastNotification;
import util.DateUtil;
import util.MoneyUtil;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * Frame utama KUMA setelah login.
 *
 * BUG FIX v3:
 * - CardLayout duplicate-add bug: placeholder hanya ditambahkan untuk dashboard.
 *   Panel lain di-add secara lazy saat pertama kali dikunjungi (tidak ada konflik key).
 * - refreshDashboard() dibungkus SwingWorker agar tidak freeze EDT.
 * - generateInsight() diperkaya dengan kalkulasi persentase + prediksi hari.
 */
public class DashboardFrame extends JFrame {

    private final User user;

    // ── Sidebar navigation ────────────────────────────────────────────────
    private final SidebarButton[] navBtns   = new SidebarButton[5];
    private final String[]        navKeys   = { "dashboard","transaksi","riwayat","laporan","profil" };
    private final String[]        navLabels = { "Dashboard","Transaksi","Riwayat","Laporan","Profil" };
    private final String[]        navIcons  = { "🏠","➕","📋","📊","👤" };

    private final JPanel      contentArea  = new JPanel(new CardLayout());
    private final CardLayout  contentCards = (CardLayout) contentArea.getLayout();

    // ── Lazy-init panels (null = belum dibuat) ────────────────────────────
    private InputTransaksiPanel inputPanel;
    private RiwayatPanel        riwayatPanel;
    private LaporanPanel        laporanPanel;
    private ProfilePanel        profilePanel;

    // ── Dashboard widgets ─────────────────────────────────────────────────
    private StatCard           saldoCard, pemasukanCard, pengeluaranCard;
    private JLabel             lblInsight1, lblInsight2, lblInsight3;
    private DefaultTableModel  recentModel;
    private AvatarPanel        sidebarAvatar;
    private JLabel             sidebarName;

    // ─────────────────────────────────────────────────────────────────────

    public DashboardFrame(User user) {
        this.user = user;
        Theme.applyGlobalUI();

        setTitle("KUMA — " + user.getNama());
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(1200, 760);
        setMinimumSize(new Dimension(1000, 650));
        setLocationRelativeTo(null);

        setContentPane(buildRoot());
        showPanel(0);
        SwingUtilities.invokeLater(this::refreshDashboard);
    }

    // ═══════════════════════════════════════════════════════════════════════
    //  ROOT LAYOUT
    // ═══════════════════════════════════════════════════════════════════════
    private JPanel buildRoot() {
        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(Theme.BG);

        contentArea.setBackground(Theme.BG);
        // PENTING: hanya tambahkan dashboard sekarang.
        // Panel lain di-add saat showPanel() pertama kali dipanggil.
        contentArea.add(buildDashboardPanel(), "dashboard");

        root.add(buildSidebar(), BorderLayout.WEST);
        root.add(contentArea,  BorderLayout.CENTER);
        return root;
    }

    // ═══════════════════════════════════════════════════════════════════════
    //  SIDEBAR
    // ═══════════════════════════════════════════════════════════════════════
    private JPanel buildSidebar() {
        JPanel sidebar = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                                    RenderingHints.VALUE_ANTIALIAS_ON);
                GradientPaint gp = new GradientPaint(
                    0, 0,           Theme.GRAD_SIDEBAR[0],
                    0, getHeight(), Theme.GRAD_SIDEBAR[1]);
                g2.setPaint(gp);
                g2.fillRect(0, 0, getWidth(), getHeight());
                g2.dispose();
            }
        };
        sidebar.setPreferredSize(new Dimension(255, 0));
        sidebar.setLayout(new BoxLayout(sidebar, BoxLayout.Y_AXIS));

        // ── Logo area ────────────────────────────────────────────────────
        JPanel logoArea = new JPanel();
        logoArea.setOpaque(false);
        logoArea.setLayout(new BoxLayout(logoArea, BoxLayout.Y_AXIS));
        logoArea.setBorder(new EmptyBorder(28, 24, 20, 24));
        logoArea.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel logoIcon = loadSidebarLogo();
        logoIcon.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel logoText = new JLabel("KUMA");
        logoText.setForeground(Color.WHITE);
        logoText.setFont(new Font("Segoe UI", Font.BOLD, 28));
        logoText.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel logoSub = new JLabel("Smart Finance Tracker");
        logoSub.setForeground(Theme.SIDEBAR_TEXT);
        logoSub.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        logoSub.setAlignmentX(Component.LEFT_ALIGNMENT);

        logoArea.add(logoIcon);
        logoArea.add(Box.createVerticalStrut(12));
        logoArea.add(logoText);
        logoArea.add(Box.createVerticalStrut(4));
        logoArea.add(logoSub);

        sidebar.add(logoArea);

        // Divider
        JSeparator div = new JSeparator();
        div.setForeground(new Color(255, 255, 255, 15));
        div.setMaximumSize(new Dimension(Integer.MAX_VALUE, 1));
        sidebar.add(div);
        sidebar.add(Box.createVerticalStrut(12));

        // ── Nav buttons ──────────────────────────────────────────────────
        JPanel navWrap = new JPanel();
        navWrap.setOpaque(false);
        navWrap.setLayout(new BoxLayout(navWrap, BoxLayout.Y_AXIS));
        navWrap.setBorder(new EmptyBorder(0, 12, 0, 12));
        navWrap.setAlignmentX(Component.LEFT_ALIGNMENT);

        for (int i = 0; i < navLabels.length; i++) {
            final int idx = i;
            SidebarButton btn = new SidebarButton(navIcons[i], navLabels[i], () -> showPanel(idx));
            navBtns[i] = btn;
            navWrap.add(btn);
            navWrap.add(Box.createVerticalStrut(4));
        }

        sidebar.add(navWrap);
        sidebar.add(Box.createVerticalGlue());

        // ── User card di bawah sidebar ────────────────────────────────────
        sidebar.add(buildSidebarUserCard());
        return sidebar;
    }

    private JLabel loadSidebarLogo() {
        try {
            java.net.URL url = getClass().getResource("/assets/icons/logo.png");
            if (url != null) {
                Image img = new ImageIcon(url).getImage()
                               .getScaledInstance(52, 52, Image.SCALE_SMOOTH);
                JLabel l = new JLabel(new ImageIcon(img));
                l.setAlignmentX(Component.LEFT_ALIGNMENT);
                return l;
            }
        } catch (Exception ignored) {}
        JLabel fallback = new JLabel("🐻");
        fallback.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 42));
        return fallback;
    }

    private JPanel buildSidebarUserCard() {
        JPanel card = new JPanel(new BorderLayout(12, 0));
        card.setBackground(new Color(255, 255, 255, 12));
        card.setBorder(new EmptyBorder(14, 18, 20, 18));
        card.setMaximumSize(new Dimension(Integer.MAX_VALUE, 72));
        card.setAlignmentX(Component.LEFT_ALIGNMENT);

        // Avatar
        sidebarAvatar = new AvatarPanel(user.getInitial(), user.getPhotoPath(), 38);

        // Info teks
        JPanel info = new JPanel();
        info.setOpaque(false);
        info.setLayout(new BoxLayout(info, BoxLayout.Y_AXIS));

        sidebarName = new JLabel(user.getNama());
        sidebarName.setForeground(Color.WHITE);
        sidebarName.setFont(Theme.BODY_BOLD);

        JLabel emailLbl = new JLabel(user.getEmail());
        emailLbl.setForeground(Theme.SIDEBAR_TEXT);
        emailLbl.setFont(Theme.SMALL);

        info.add(sidebarName);
        info.add(Box.createVerticalStrut(2));
        info.add(emailLbl);

        card.add(sidebarAvatar, BorderLayout.WEST);
        card.add(info,          BorderLayout.CENTER);
        return card;
    }

    // ═══════════════════════════════════════════════════════════════════════
    //  NAVIGATION  —  FIX: tidak ada duplicate add ke CardLayout
    // ═══════════════════════════════════════════════════════════════════════
    public void showPanel(int idx) {
        // Update nav highlight
        for (int i = 0; i < navBtns.length; i++) {
            if (navBtns[i] != null) navBtns[i].setActive(i == idx);
        }

        // Lazy init: buat panel hanya saat pertama kali dikunjungi
        // Setiap panel HANYA di-add sekali ke contentArea
        switch (idx) {
            case 1 -> {
                if (inputPanel == null) {
                    inputPanel = new InputTransaksiPanel(user, this);
                    contentArea.add(inputPanel, "transaksi");
                }
            }
            case 2 -> {
                if (riwayatPanel == null) {
                    riwayatPanel = new RiwayatPanel(user, this);
                    contentArea.add(riwayatPanel, "riwayat");
                } else {
                    riwayatPanel.loadData(); // refresh data saat pindah ke riwayat
                }
            }
            case 3 -> {
                if (laporanPanel == null) {
                    laporanPanel = new LaporanPanel(user);
                    contentArea.add(laporanPanel, "laporan");
                }
            }
            case 4 -> {
                if (profilePanel == null) {
                    profilePanel = new ProfilePanel(user, this);
                    contentArea.add(profilePanel, "profil");
                }
            }
        }

        contentCards.show(contentArea, navKeys[idx]);
        contentArea.revalidate();
        contentArea.repaint();
    }

    // ═══════════════════════════════════════════════════════════════════════
    //  DASHBOARD PANEL
    // ═══════════════════════════════════════════════════════════════════════
    private JPanel buildDashboardPanel() {
        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(Theme.BG);

        JPanel wrapper = new JPanel();
        wrapper.setBackground(Theme.BG);
        wrapper.setLayout(new BoxLayout(wrapper, BoxLayout.Y_AXIS));
        wrapper.setBorder(new EmptyBorder(28, 32, 32, 32));

        // ── Header ───────────────────────────────────────────────────────
        wrapper.add(buildDashboardHeader());
        wrapper.add(Box.createVerticalStrut(28));

        // ── Stat cards ───────────────────────────────────────────────────
        saldoCard       = new StatCard(safeIcon("/assets/icons/wallet.png",      28), "Saldo Bulan Ini", Theme.GRAD_BALANCE);
        pemasukanCard   = new StatCard(safeIcon("/assets/icons/income.png",      28), "Pemasukan",        Theme.GRAD_INCOME);
        pengeluaranCard = new StatCard(safeIcon("/assets/icons/expense.png",     28), "Pengeluaran",      Theme.GRAD_EXPENSE);

        JPanel cards = new JPanel(new GridLayout(1, 3, 20, 0));
        cards.setOpaque(false);
        cards.setMaximumSize(new Dimension(Integer.MAX_VALUE, 155));
        cards.setAlignmentX(Component.LEFT_ALIGNMENT);
        cards.add(saldoCard);
        cards.add(pemasukanCard);
        cards.add(pengeluaranCard);

        wrapper.add(cards);
        wrapper.add(Box.createVerticalStrut(24));

        // ── Insight box ──────────────────────────────────────────────────
        JPanel insightRow = buildInsightBox();
        insightRow.setAlignmentX(Component.LEFT_ALIGNMENT);
        wrapper.add(insightRow);
        wrapper.add(Box.createVerticalStrut(24));

        // ── Recent transactions ──────────────────────────────────────────
        JPanel recentCard = buildRecentTable();
        recentCard.setAlignmentX(Component.LEFT_ALIGNMENT);
        wrapper.add(recentCard);

        JScrollPane scroll = Theme.scrollPane(wrapper);
        root.add(scroll, BorderLayout.CENTER);
        return root;
    }

    private JPanel buildDashboardHeader() {
        JPanel header = new JPanel(new BorderLayout(0, 6));
        header.setOpaque(false);
        header.setMaximumSize(new Dimension(Integer.MAX_VALUE, 80));
        header.setAlignmentX(Component.LEFT_ALIGNMENT);

        // Kiri: greeting
        JPanel left = new JPanel();
        left.setOpaque(false);
        left.setLayout(new BoxLayout(left, BoxLayout.Y_AXIS));

        JLabel greeting = makeGreetingLabel();
        greeting.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel subtitle = new JLabel("Pantau kondisi keuanganmu secara real-time");
        subtitle.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        subtitle.setForeground(Theme.MUTED);
        subtitle.setAlignmentX(Component.LEFT_ALIGNMENT);

        left.add(greeting);
        left.add(Box.createVerticalStrut(5));
        left.add(subtitle);

        // Kanan: tanggal + avatar kecil
        JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        right.setOpaque(false);

        JLabel dateLbl = new JLabel(DateUtil.toDisplay(LocalDate.now()));
        dateLbl.setForeground(new Color(0x6366F1));
        dateLbl.setFont(new Font("Segoe UI", Font.PLAIN, 13));

        AvatarPanel headerAvatar = new AvatarPanel(user.getInitial(), user.getPhotoPath(), 34);

        right.add(dateLbl);
        right.add(headerAvatar);

        header.add(left,  BorderLayout.CENTER);
        header.add(right, BorderLayout.EAST);
        return header;
    }

    private JLabel makeGreetingLabel() {
        String greeting = getGreetingByTime() + ", " + user.getNama();
        try {
            java.net.URL url = getClass().getResource("/assets/icons/wave.png");
            if (url != null) {
                Image img = new ImageIcon(url).getImage().getScaledInstance(28, 28, Image.SCALE_SMOOTH);
                JLabel l = new JLabel(greeting, new ImageIcon(img), JLabel.LEFT);
                l.setIconTextGap(10);
                l.setFont(new Font("Segoe UI", Font.BOLD, 30));
                l.setForeground(Theme.TEXT);
                return l;
            }
        } catch (Exception ignored) {}
        JLabel l = new JLabel(greeting);
        l.setFont(new Font("Segoe UI", Font.BOLD, 30));
        l.setForeground(Theme.TEXT);
        return l;
    }

    private String getGreetingByTime() {
        int hour = java.time.LocalTime.now().getHour();
        if (hour < 12) return "Selamat Pagi";
        if (hour < 15) return "Selamat Siang";
        if (hour < 18) return "Selamat Sore";
        return "Selamat Malam";
    }

    // ── Insight Box ──────────────────────────────────────────────────────
    private JPanel buildInsightBox() {
        JPanel card = new JPanel(new BorderLayout(0, 12));
        card.setBackground(Color.WHITE);
        card.setMaximumSize(new Dimension(Integer.MAX_VALUE, 160));
        card.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(0xFDE68A), 1),
            new EmptyBorder(18, 22, 18, 22)));

        // Header insight
        JPanel hdr = new JPanel(new BorderLayout());
        hdr.setOpaque(false);

        JLabel title = new JLabel("💡 Financial Insight");
        title.setFont(new Font("Segoe UI", Font.BOLD, 15));
        title.setForeground(Theme.WARN_TEXT);

        JLabel sub = new JLabel("Bulan " + DateUtil.toMonthYear(LocalDate.now()));
        sub.setFont(Theme.SMALL);
        sub.setForeground(Theme.MUTED);

        hdr.add(title, BorderLayout.WEST);
        hdr.add(sub,   BorderLayout.EAST);

        // Tiga baris insight
        JPanel lines = new JPanel();
        lines.setOpaque(false);
        lines.setLayout(new BoxLayout(lines, BoxLayout.Y_AXIS));

        lblInsight1 = insightLbl();
        lblInsight2 = insightLbl();
        lblInsight3 = insightLbl();

        lines.add(lblInsight1);
        lines.add(Box.createVerticalStrut(4));
        lines.add(lblInsight2);
        lines.add(Box.createVerticalStrut(4));
        lines.add(lblInsight3);

        card.add(hdr,   BorderLayout.NORTH);
        card.add(lines, BorderLayout.CENTER);
        return card;
    }

    private JLabel insightLbl() {
        JLabel l = new JLabel(" ");
        l.setFont(Theme.BODY);
        l.setForeground(Theme.WARN_TEXT);
        l.setAlignmentX(Component.LEFT_ALIGNMENT);
        return l;
    }

    // ── Recent Table ─────────────────────────────────────────────────────
    private JPanel buildRecentTable() {
        JPanel wrapper = new JPanel(new BorderLayout(0, 14));
        wrapper.setBackground(Color.WHITE);
        wrapper.setMaximumSize(new Dimension(Integer.MAX_VALUE, 350));
        wrapper.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(Theme.BORDER),
            new EmptyBorder(20, 22, 20, 22)));

        // Header row dengan tombol "Lihat Semua"
        JPanel hdr = new JPanel(new BorderLayout());
        hdr.setOpaque(false);

        JLabel title = new JLabel("Transaksi Terakhir");
        title.setFont(Theme.H3);
        title.setForeground(Theme.TEXT);

        JButton lihatSemua = Theme.softButton("Lihat Semua →");
        lihatSemua.setFont(Theme.SMALL_BOLD);
        lihatSemua.setBorder(new EmptyBorder(4, 10, 4, 10));
        lihatSemua.addActionListener(e -> showPanel(2));

        hdr.add(title,     BorderLayout.WEST);
        hdr.add(lihatSemua,BorderLayout.EAST);

        // Table
        recentModel = new DefaultTableModel(
            new String[]{"Tanggal", "Kategori", "Catatan", "Nominal"}, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };

        KumaTable table = new KumaTable(recentModel);
        table.setRowHeight(40);
        table.setNominalColumn(3);
        table.setBackground(Color.WHITE);

        JScrollPane sp = new JScrollPane(table);
        sp.setBorder(null);
        sp.getViewport().setBackground(Color.WHITE);

        wrapper.add(hdr, BorderLayout.NORTH);
        wrapper.add(sp,  BorderLayout.CENTER);
        return wrapper;
    }

    // ═══════════════════════════════════════════════════════════════════════
    //  REFRESH LOGIC  (background worker untuk tidak freeze UI)
    // ═══════════════════════════════════════════════════════════════════════
    public void refreshDashboard() {
        new SwingWorker<Object[], Void>() {
            @Override
            protected Object[] doInBackground() throws Exception {
                Rekap rekap         = TransaksiService.rekapBulanIni(user.getId());
                List<Transaksi> all = TransaksiService.getAll(user.getId());
                List<Object[]> kat  = TransaksiService.rekapKategoriBulanIni(user.getId());
                return new Object[]{ rekap, all, kat };
            }

            @Override
            @SuppressWarnings("unchecked")
            protected void done() {
                try {
                    Object[] result = get();
                    Rekap             rekap = (Rekap)             result[0];
                    List<Transaksi>   all   = (List<Transaksi>)   result[1];
                    List<Object[]>    kat   = (List<Object[]>)    result[2];

                    // Update stat cards
                    saldoCard.setAmount(rekap.getSaldo());
                    pemasukanCard.setAmount(rekap.getPemasukan());
                    pengeluaranCard.setAmount(rekap.getPengeluaran());

                    // Change text (jumlah transaksi bulan ini)
                    long countBulanIni = all.stream()
                        .filter(t -> t.getTanggal().getMonth() == LocalDate.now().getMonth()
                                  && t.getTanggal().getYear()  == LocalDate.now().getYear())
                        .count();
                    saldoCard.setChangeText(countBulanIni + " transaksi bulan ini");

                    // Recent 5 rows
                    recentModel.setRowCount(0);
                    all.stream().limit(5).forEach(t -> {
                        String nom = (t.isPemasukan() ? "+" : "-") + MoneyUtil.rupiah(t.getNominal());
                        recentModel.addRow(new Object[]{
                            DateUtil.toDisplay(t.getTanggal()),
                            t.getKategori(),
                            t.getCatatan().isBlank() ? "—" : t.getCatatan(),
                            nom
                        });
                    });

                    // Insight
                    generateInsight(rekap, kat);

                } catch (Exception ex) {
                    ex.printStackTrace();
                    lblInsight1.setText("Gagal memuat data: " + ex.getMessage());
                }
            }
        }.execute();
    }

    private void generateInsight(Rekap rekap, List<Object[]> kat) {
        List<String> insights = new ArrayList<>();
        long saldo      = rekap.getSaldo();
        long pemasukan  = rekap.getPemasukan();
        long pengeluaran= rekap.getPengeluaran();
        long sisaHari   = DateUtil.sisaHariBulanIni(LocalDate.now());

        // Insight 1: Status saldo
        if (pemasukan == 0) {
            insights.add("• Belum ada pemasukan bulan ini. Catat uang saku dulu! 💰");
        } else if (saldo < 0) {
            insights.add("• ⚠ Pengeluaran melebihi pemasukan " + MoneyUtil.rupiah(Math.abs(saldo)));
        } else {
            long pct = pengeluaran * 100 / pemasukan;
            if (pct > 85)
                insights.add("• Pengeluaran sudah " + pct + "% dari pemasukan — hampir habis! 🔴");
            else if (pct > 60)
                insights.add("• Pengeluaran " + pct + "% dari pemasukan. Mulai hemat. 🟡");
            else
                insights.add("• Keuangan sehat! Baru " + pct + "% terpakai bulan ini. ✅");
        }

        // Insight 2: Estimasi harian
        if (saldo > 0 && sisaHari > 0) {
            long perHari = saldo / sisaHari;
            insights.add("• Sisa " + sisaHari + " hari, rata-rata bisa pakai "
                         + MoneyUtil.rupiahShort(perHari) + "/hari");
        } else if (saldo <= 0 && pemasukan > 0) {
            insights.add("• Saldo habis atau minus — pertimbangkan cari pemasukan tambahan.");
        }

        // Insight 3: Kategori terbesar
        if (!kat.isEmpty()) {
            Object[] top = kat.get(0);
            insights.add("• Pengeluaran terbesar: " + top[0] + " ("
                         + MoneyUtil.rupiah((Long) top[1]) + ")");
        }

        lblInsight1.setText(insights.size() > 0 ? insights.get(0) : " ");
        lblInsight2.setText(insights.size() > 1 ? insights.get(1) : " ");
        lblInsight3.setText(insights.size() > 2 ? insights.get(2) : " ");
    }

    // ═══════════════════════════════════════════════════════════════════════
    //  PUBLIC API (dipanggil dari child panel)
    // ═══════════════════════════════════════════════════════════════════════

    /** Refresh dashboard + semua panel yang sudah di-init */
    public void refreshAll() {
        refreshDashboard();
        if (riwayatPanel != null) riwayatPanel.loadData();
        if (laporanPanel != null) laporanPanel.refresh();
    }

    /** Update nama di sidebar (dipanggil dari ProfilePanel) */
    public void updateSidebarUser() {
        sidebarName.setText(user.getNama());
        sidebarAvatar.updateInitial(user.getInitial());
        sidebarAvatar.updatePhoto(user.getPhotoPath());
        setTitle("KUMA — " + user.getNama());
    }

    /** Tampilkan toast notification dari child panel */
    public void showToast(String msg, ToastNotification.Type type) {
        ToastNotification.show(this, msg, type);
    }

    public User getUser() { return user; }

    public void logout() {
        dispose();
        SwingUtilities.invokeLater(() -> new LoginFrame().setVisible(true));
    }

    // ── Utility ─────────────────────────────────────────────────────────
    private ImageIcon safeIcon(String path, int size) {
        try {
            java.net.URL url = getClass().getResource(path);
            if (url != null) {
                Image img = new ImageIcon(url).getImage()
                               .getScaledInstance(size, size, Image.SCALE_SMOOTH);
                return new ImageIcon(img);
            }
        } catch (Exception ignored) {}
        return new ImageIcon();
    }
}