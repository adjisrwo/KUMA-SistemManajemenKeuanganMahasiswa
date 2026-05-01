package ui;

import model.Rekap;
import model.Transaksi;
import model.User;
import service.TransaksiService;
import theme.Theme;
import util.DateUtil;
import util.MoneyUtil;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.time.LocalDate;
import java.util.List;

public class LaporanPanel extends JPanel {

    private final User user;

    private JComboBox<String> cbBulan;
    private JLabel lblPemasukan, lblPengeluaran, lblSaldo, lblJumlah;
    private JPanel  chartPanel;
    private JPanel  katPanel;

    // Data bar chart sederhana (6 bulan terakhir)
    private long[] barPemasukan  = new long[6];
    private long[] barPengeluaran= new long[6];
    private String[] barLabels   = new String[6];

    public LaporanPanel(User user) {
        this.user = user;
        setLayout(new BorderLayout());
        setBackground(Theme.BG);

        add(buildHeader(), BorderLayout.NORTH);

        JScrollPane sp = new JScrollPane(buildContent());
        sp.setBorder(null);
        sp.getVerticalScrollBar().setUnitIncrement(12);
        add(sp, BorderLayout.CENTER);

        refresh();
    }

    private JPanel buildHeader() {
        JPanel p = new JPanel(new BorderLayout());
        p.setBackground(Theme.BG);
        p.setBorder(new EmptyBorder(22, 24, 10, 24));

        JLabel title = new JLabel("Laporan Keuangan 📊");
        title.setFont(Theme.H1);
        title.setForeground(Theme.TEXT);
        JLabel sub = Theme.muted("Rekap bulanan dan grafik pengeluaran kamu");
        p.add(title, BorderLayout.NORTH);
        p.add(sub, BorderLayout.SOUTH);
        return p;
    }

    private JPanel buildContent() {
        JPanel content = new JPanel();
        content.setBackground(Theme.BG);
        content.setLayout(new BoxLayout(content, BoxLayout.Y_AXIS));
        content.setBorder(new EmptyBorder(0, 24, 24, 24));

        // --- Filter bulan ---
        JPanel filterRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        filterRow.setOpaque(false);
        filterRow.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
        filterRow.setAlignmentX(Component.LEFT_ALIGNMENT);

        String[] bulanOpts = buildBulanOptions();
        cbBulan = new JComboBox<>(bulanOpts);
        cbBulan.setFont(Theme.BODY);
        cbBulan.addActionListener(e -> refreshRekap());

        JButton btnRefresh = Theme.softButton("🔄 Refresh");
        btnRefresh.addActionListener(e -> refresh());

        filterRow.add(Theme.label("Bulan Laporan:"));
        filterRow.add(cbBulan);
        filterRow.add(btnRefresh);
        content.add(filterRow);
        content.add(Box.createVerticalStrut(14));

        // --- Summary cards rekap bulan ---
        JPanel cards = new JPanel(new GridLayout(1, 3, 14, 0));
        cards.setOpaque(false);
        cards.setMaximumSize(new Dimension(Integer.MAX_VALUE, 110));
        cards.setAlignmentX(Component.LEFT_ALIGNMENT);

        lblPemasukan  = buildBigLabel("Rp 0");
        lblPengeluaran= buildBigLabel("Rp 0");
        lblSaldo      = buildBigLabel("Rp 0");

        cards.add(buildStatCard("📈 Total Pemasukan",  lblPemasukan,   Theme.INCOME_SOFT,  Theme.INCOME));
        cards.add(buildStatCard("📉 Total Pengeluaran",lblPengeluaran, Theme.EXPENSE_SOFT, Theme.EXPENSE));
        cards.add(buildStatCard("💰 Saldo Akhir",      lblSaldo,       Theme.BALANCE_SOFT, Theme.BALANCE));

        content.add(cards);
        content.add(Box.createVerticalStrut(18));

        // --- Bar Chart ---
        JPanel chartCard = new JPanel(new BorderLayout(0, 10));
        chartCard.setBackground(Theme.CARD);
        chartCard.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Theme.BORDER),
                new EmptyBorder(16, 18, 16, 18)));
        chartCard.setMaximumSize(new Dimension(Integer.MAX_VALUE, 280));
        chartCard.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel chartTitle = new JLabel("Grafik 6 Bulan Terakhir");
        chartTitle.setFont(Theme.H3);
        chartTitle.setForeground(Theme.TEXT);

        chartPanel = new BarChartPanel();
        chartPanel.setPreferredSize(new Dimension(0, 200));

        JPanel legend = new JPanel(new FlowLayout(FlowLayout.LEFT, 16, 0));
        legend.setOpaque(false);
        legend.add(legendItem(Theme.INCOME,  "Pemasukan"));
        legend.add(legendItem(Theme.EXPENSE, "Pengeluaran"));

        chartCard.add(chartTitle, BorderLayout.NORTH);
        chartCard.add(chartPanel, BorderLayout.CENTER);
        chartCard.add(legend, BorderLayout.SOUTH);

        content.add(chartCard);
        content.add(Box.createVerticalStrut(18));

        // --- Top kategori pengeluaran ---
        JPanel katCard = new JPanel(new BorderLayout(0, 10));
        katCard.setBackground(Theme.CARD);
        katCard.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Theme.BORDER),
                new EmptyBorder(16, 18, 16, 18)));
        katCard.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel katTitle = new JLabel("Top Kategori Pengeluaran (Bulan Ini)");
        katTitle.setFont(Theme.H3);
        katTitle.setForeground(Theme.TEXT);

        katPanel = new JPanel();
        katPanel.setOpaque(false);
        katPanel.setLayout(new BoxLayout(katPanel, BoxLayout.Y_AXIS));

        katCard.add(katTitle, BorderLayout.NORTH);
        katCard.add(katPanel, BorderLayout.CENTER);

        content.add(katCard);
        return content;
    }

    private JPanel buildStatCard(String title, JLabel lblAmount, Color bg, Color accent) {
        JPanel p = new JPanel(new BorderLayout(0, 6));
        p.setBackground(bg);
        p.setBorder(new EmptyBorder(16, 18, 16, 18));

        JLabel t = new JLabel(title);
        t.setFont(Theme.BODY_BOLD);
        t.setForeground(accent);

        lblAmount.setForeground(accent);
        p.add(t, BorderLayout.NORTH);
        p.add(lblAmount, BorderLayout.CENTER);
        return p;
    }

    private JLabel buildBigLabel(String text) {
        JLabel l = new JLabel(text);
        l.setFont(new Font("Segoe UI", Font.BOLD, 18));
        return l;
    }

    private JPanel legendItem(Color color, String label) {
        JPanel p = new JPanel(new FlowLayout(FlowLayout.LEFT, 4, 0));
        p.setOpaque(false);
        JPanel dot = new JPanel() {
            @Override protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                g.setColor(color);
                g.fillRoundRect(0, 4, 12, 12, 4, 4);
            }
        };
        dot.setOpaque(false);
        dot.setPreferredSize(new Dimension(14, 20));
        p.add(dot);
        p.add(Theme.muted(label));
        return p;
    }

    private String[] buildBulanOptions() {
        LocalDate now = LocalDate.now();
        String[] opts = new String[12];
        for (int i = 0; i < 12; i++) {
            LocalDate d = now.minusMonths(i);
            opts[i] = d.getYear() + "-" + String.format("%02d", d.getMonthValue());
        }
        return opts;
    }

    public void refresh() {
        try {
            // Build 6 bulan terakhir data
            LocalDate now = LocalDate.now();
            for (int i = 0; i < 6; i++) {
                LocalDate m = now.minusMonths(5 - i);
                Rekap r = TransaksiService.rekapBulanIni(user.getId());
                // Rekap actual per bulan
                LocalDate from = m.withDayOfMonth(1);
                LocalDate to   = m.withDayOfMonth(m.lengthOfMonth());
                Rekap rm = TransaksiService.rekapRange(user.getId(), from, to);
                barPemasukan[i]   = rm.getPemasukan();
                barPengeluaran[i] = rm.getPengeluaran();
                barLabels[i]      = String.format("%02d/%d", m.getMonthValue(), m.getYear() % 100);
            }
            chartPanel.repaint();

            // Rekap kategori bulan ini
            refreshKategori();

            refreshRekap();
        } catch (Exception ex) {
            System.err.println("Laporan error: " + ex.getMessage());
        }
    }

    private void refreshRekap() {
        try {
            String sel = (String) cbBulan.getSelectedItem();
            int tahun   = Integer.parseInt(sel.substring(0, 4));
            int bulanNo = Integer.parseInt(sel.substring(5));
            LocalDate from = LocalDate.of(tahun, bulanNo, 1);
            LocalDate to   = from.withDayOfMonth(from.lengthOfMonth());
            Rekap rekap = TransaksiService.rekapRange(user.getId(), from, to);

            lblPemasukan.setText(MoneyUtil.rupiah(rekap.getPemasukan()));
            lblPengeluaran.setText(MoneyUtil.rupiah(rekap.getPengeluaran()));
            lblSaldo.setText(MoneyUtil.rupiah(rekap.getSaldo()));
        } catch (Exception ex) {
            System.err.println("Refresh rekap error: " + ex.getMessage());
        }
    }

    private void refreshKategori() throws Exception {
        katPanel.removeAll();
        List<Object[]> list = TransaksiService.rekapKategoriBulanIni(user.getId());

        if (list.isEmpty()) {
            katPanel.add(Theme.muted("Belum ada pengeluaran bulan ini."));
        } else {
            long max = (Long) list.get(0)[1];
            for (Object[] row : list) {
                String kat  = (String) row[0];
                long   amt  = (Long)   row[1];
                int    pct  = max > 0 ? (int)(amt * 100 / max) : 0;
                katPanel.add(buildKatRow(kat, amt, pct));
            }
        }
        katPanel.revalidate();
        katPanel.repaint();
    }

    private JPanel buildKatRow(String kat, long amt, int pct) {
        JPanel row = new JPanel(new BorderLayout(10, 0));
        row.setOpaque(false);
        row.setBorder(new EmptyBorder(4, 0, 4, 0));
        row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        row.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel lblKat = new JLabel(kat);
        lblKat.setFont(Theme.BODY);
        lblKat.setForeground(Theme.TEXT);
        lblKat.setPreferredSize(new Dimension(150, 24));

        // Progress bar sederhana
        JPanel barRow = new JPanel(new BorderLayout(6, 0));
        barRow.setOpaque(false);

        JProgressBar bar = new JProgressBar(0, 100);
        bar.setValue(pct);
        bar.setBackground(Theme.SURFACE);
        bar.setForeground(Theme.EXPENSE);
        bar.setBorderPainted(false);
        bar.setPreferredSize(new Dimension(0, 10));

        JLabel lblAmt = new JLabel(MoneyUtil.rupiah(amt));
        lblAmt.setFont(Theme.SMALL_BOLD);
        lblAmt.setForeground(Theme.EXPENSE);
        lblAmt.setPreferredSize(new Dimension(120, 24));
        lblAmt.setHorizontalAlignment(SwingConstants.RIGHT);

        barRow.add(bar, BorderLayout.CENTER);

        row.add(lblKat,   BorderLayout.WEST);
        row.add(barRow,   BorderLayout.CENTER);
        row.add(lblAmt,   BorderLayout.EAST);
        return row;
    }

    // ===================================================================
    // INNER: Simple Bar Chart (pure Swing, no library)
    // ===================================================================
    private class BarChartPanel extends JPanel {
        BarChartPanel() { setOpaque(false); }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g;
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            int w = getWidth(), h = getHeight();
            int padL = 10, padR = 10, padT = 10, padB = 24;
            int chartW = w - padL - padR;
            int chartH = h - padT - padB;

            int n = barLabels.length;
            if (n == 0) return;

            // Max value
            long maxVal = 1;
            for (int i = 0; i < n; i++) {
                maxVal = Math.max(maxVal, Math.max(barPemasukan[i], barPengeluaran[i]));
            }

            int groupW = chartW / n;
            int barW   = Math.max(8, groupW / 3);

            for (int i = 0; i < n; i++) {
                int x = padL + i * groupW + groupW / 2;

                // Pemasukan bar
                int hIn = (int)(barPemasukan[i] * chartH / maxVal);
                g2.setColor(new Color(22, 163, 74, 180));
                g2.fillRoundRect(x - barW - 2, padT + chartH - hIn, barW, hIn, 4, 4);

                // Pengeluaran bar
                int hOut = (int)(barPengeluaran[i] * chartH / maxVal);
                g2.setColor(new Color(220, 38, 38, 180));
                g2.fillRoundRect(x + 2, padT + chartH - hOut, barW, hOut, 4, 4);

                // Label bulan
                g2.setColor(Theme.MUTED);
                g2.setFont(Theme.SMALL);
                FontMetrics fm = g2.getFontMetrics();
                String lbl = barLabels[i];
                g2.drawString(lbl, x - fm.stringWidth(lbl)/2, h - 6);
            }

            // Baseline
            g2.setColor(Theme.BORDER);
            g2.drawLine(padL, padT + chartH, w - padR, padT + chartH);
        }
    }
}