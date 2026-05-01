package ui;

import model.User;
import service.TransaksiService;
import theme.Theme;
import util.DateUtil;
import util.MoneyUtil;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.time.LocalDate;

public class InputTransaksiPanel extends JPanel {

    private final User          user;
    private final DashboardFrame frame;

    // Form fields
    private JComboBox<String>  cbTipe;
    private JComboBox<String>  cbKategori;
    private JTextField         tfNominal;
    private JTextField         tfTanggal;
    private JTextArea          taCatatan;

    // Quick-add buttons
    private JButton btnPemasukan, btnPengeluaran;

    public InputTransaksiPanel(User user, DashboardFrame frame) {
        this.user  = user;
        this.frame = frame;

        setLayout(new BorderLayout());
        setBackground(Theme.BG);

        add(buildHeader(), BorderLayout.NORTH);
        add(buildContent(), BorderLayout.CENTER);
    }

    private JPanel buildHeader() {
        JPanel p = new JPanel(new BorderLayout());
        p.setBackground(Theme.BG);
        p.setBorder(new EmptyBorder(22, 24, 10, 24));

        JLabel title = new JLabel("Tambah Transaksi ➕");
        title.setFont(Theme.H1);
        title.setForeground(Theme.TEXT);

        JLabel sub = Theme.muted("Catat pemasukan atau pengeluaran dalam hitungan detik");
        p.add(title, BorderLayout.NORTH);
        p.add(sub, BorderLayout.SOUTH);
        return p;
    }

    private JPanel buildContent() {
        JPanel wrapper = new JPanel(new GridBagLayout());
        wrapper.setBackground(Theme.BG);
        wrapper.setBorder(new EmptyBorder(0, 24, 24, 24));

        JPanel card = new JPanel();
        card.setBackground(Theme.CARD);
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Theme.BORDER),
                new EmptyBorder(24, 28, 24, 28)));

        // --- Quick buttons di atas ---
        JPanel quickRow = new JPanel(new GridLayout(1, 2, 12, 0));
        quickRow.setOpaque(false);
        quickRow.setMaximumSize(new Dimension(Integer.MAX_VALUE, 52));
        quickRow.setAlignmentX(Component.LEFT_ALIGNMENT);

        btnPemasukan  = buildQuickBtn("📈  Pemasukan", Theme.INCOME);
        btnPengeluaran= buildQuickBtn("📉  Pengeluaran", Theme.EXPENSE);

        btnPemasukan.addActionListener(e  -> setTipe("pemasukan"));
        btnPengeluaran.addActionListener(e-> setTipe("pengeluaran"));

        quickRow.add(btnPemasukan);
        quickRow.add(btnPengeluaran);

        // --- Form grid ---
        JPanel form = new JPanel(new GridBagLayout());
        form.setOpaque(false);
        form.setAlignmentX(Component.LEFT_ALIGNMENT);

        GridBagConstraints g = new GridBagConstraints();
        g.insets = new Insets(8, 0, 0, 12);
        g.fill = GridBagConstraints.HORIZONTAL;
        g.anchor = GridBagConstraints.WEST;

        // Tipe
        g.gridx = 0; g.gridy = 0; g.weightx = 0; g.ipadx = 0;
        form.add(Theme.label("Jenis Transaksi"), g);
        g.gridx = 1; g.weightx = 1;
        cbTipe = new JComboBox<>(new String[]{"pemasukan", "pengeluaran"});
        cbTipe.setFont(Theme.BODY);
        cbTipe.addActionListener(e -> updateKategori());
        form.add(cbTipe, g);

        // Kategori
        g.gridx = 0; g.gridy++; g.weightx = 0;
        form.add(Theme.label("Kategori"), g);
        g.gridx = 1; g.weightx = 1;
        cbKategori = new JComboBox<>(TransaksiService.KATEGORI_PEMASUKAN);
        cbKategori.setFont(Theme.BODY);
        form.add(cbKategori, g);

        // Nominal
        g.gridx = 0; g.gridy++; g.weightx = 0;
        form.add(Theme.label("Nominal (Rp)"), g);
        g.gridx = 1; g.weightx = 1;
        tfNominal = Theme.inputField();
        tfNominal.setToolTipText("Contoh: 50000");
        form.add(tfNominal, g);

        // Tanggal
        g.gridx = 0; g.gridy++; g.weightx = 0;
        form.add(Theme.label("Tanggal"), g);
        g.gridx = 1; g.weightx = 1;
        tfTanggal = Theme.inputField();
        tfTanggal.setText(LocalDate.now().toString());
        tfTanggal.setToolTipText("Format: YYYY-MM-DD");
        form.add(tfTanggal, g);

        // Catatan
        g.gridx = 0; g.gridy++; g.weightx = 0; g.anchor = GridBagConstraints.NORTHWEST;
        form.add(Theme.label("Catatan"), g);
        g.gridx = 1; g.weightx = 1; g.anchor = GridBagConstraints.WEST;
        taCatatan = new JTextArea(3, 0);
        taCatatan.setFont(Theme.BODY);
        taCatatan.setLineWrap(true);
        taCatatan.setWrapStyleWord(true);
        JScrollPane spCatatan = new JScrollPane(taCatatan);
        spCatatan.setBorder(BorderFactory.createLineBorder(Theme.BORDER));
        form.add(spCatatan, g);

        // Tombol aksi
        g.gridx = 1; g.gridy++; g.anchor = GridBagConstraints.EAST; g.weightx = 0;
        JPanel btnRow = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        btnRow.setOpaque(false);

        JButton btnReset = Theme.softButton("Reset");
        JButton btnSimpan = Theme.primaryButton("💾  Simpan Transaksi");
        btnReset.addActionListener(e -> resetForm());
        btnSimpan.addActionListener(e -> simpan());
        tfNominal.addActionListener(e -> simpan());

        btnRow.add(btnReset);
        btnRow.add(btnSimpan);
        form.add(btnRow, g);

        card.add(quickRow);
        card.add(Box.createVerticalStrut(20));
        card.add(form);

        GridBagConstraints gw = new GridBagConstraints();
        gw.fill = GridBagConstraints.BOTH;
        gw.weightx = 1; gw.weighty = 1;
        gw.gridx = 0; gw.gridy = 0;
        gw.insets = new Insets(0, 0, 0, 0);
        wrapper.add(card, gw);

        return wrapper;
    }

    private JButton buildQuickBtn(String label, Color color) {
        JButton b = new JButton(label);
        b.setFont(new Font("Segoe UI", Font.BOLD, 14));
        b.setBackground(color);
        b.setForeground(Color.WHITE);
        b.setOpaque(true);
        b.setFocusPainted(false);
        b.setBorderPainted(false);
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        b.setBorder(new EmptyBorder(12, 16, 12, 16));
        return b;
    }

    private void setTipe(String tipe) {
        cbTipe.setSelectedItem(tipe);
        updateKategori();
        tfNominal.requestFocus();
    }

    private void updateKategori() {
        String tipe = (String) cbTipe.getSelectedItem();
        cbKategori.removeAllItems();
        String[] cats = "pemasukan".equals(tipe)
                ? TransaksiService.KATEGORI_PEMASUKAN
                : TransaksiService.KATEGORI_PENGELUARAN;
        for (String c : cats) cbKategori.addItem(c);

        // Update visual quick buttons
        btnPemasukan.setOpaque("pemasukan".equals(tipe));
        btnPemasukan.setBackground("pemasukan".equals(tipe) ? Theme.INCOME : Theme.SURFACE);
        btnPengeluaran.setOpaque("pengeluaran".equals(tipe));
        btnPengeluaran.setBackground("pengeluaran".equals(tipe) ? Theme.EXPENSE : Theme.SURFACE);
    }

    private void simpan() {
        try {
            String tipe      = (String) cbTipe.getSelectedItem();
            String kategori  = (String) cbKategori.getSelectedItem();
            long   nominal   = MoneyUtil.parse(tfNominal.getText());
            LocalDate tanggal;
            try {
                tanggal = LocalDate.parse(tfTanggal.getText().trim());
            } catch (Exception e) {
                showError("Format tanggal salah.\nContoh: 2025-01-15");
                return;
            }
            String catatan = taCatatan.getText().trim();

            TransaksiService.tambah(user.getId(), tipe, kategori, nominal, tanggal, catatan);

            JOptionPane.showMessageDialog(this,
                    "✅ Transaksi berhasil disimpan!\n" +
                    tipe.substring(0,1).toUpperCase() + tipe.substring(1) +
                    " " + MoneyUtil.rupiah(nominal) + " – " + kategori,
                    "Berhasil", JOptionPane.INFORMATION_MESSAGE);

            resetForm();
            frame.refreshAll();

        } catch (Exception ex) {
            showError(ex.getMessage());
        }
    }

    private void resetForm() {
        cbTipe.setSelectedIndex(0);
        updateKategori();
        tfNominal.setText("");
        tfTanggal.setText(LocalDate.now().toString());
        taCatatan.setText("");
        tfNominal.requestFocus();
    }

    private void showError(String msg) {
        JOptionPane.showMessageDialog(this, "⚠ " + msg, "Validasi", JOptionPane.WARNING_MESSAGE);
    }
}