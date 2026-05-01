package ui;

import model.User;
import service.TransaksiService;
import theme.Theme;
import util.MoneyUtil;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.time.LocalDate;

public class EditTransaksiDialog extends JDialog {

    private final User   user;
    private final int    transaksiId;
    private boolean      saved = false;

    private JComboBox<String>  cbTipe;
    private JComboBox<String>  cbKategori;
    private JTextField         tfNominal;
    private JTextField         tfTanggal;
    private JTextArea          taCatatan;

    public EditTransaksiDialog(Window owner, User user, int id,
                               String tipe, String kategori,
                               String nominal, String tanggal, String catatan) {
        super(owner, "Edit Transaksi #" + id, ModalityType.APPLICATION_MODAL);
        this.user         = user;
        this.transaksiId  = id;

        setSize(460, 440);
        setLocationRelativeTo(owner);
        setResizable(false);

        JPanel root = new JPanel();
        root.setBackground(Theme.CARD);
        root.setLayout(new BoxLayout(root, BoxLayout.Y_AXIS));
        root.setBorder(new EmptyBorder(24, 28, 24, 28));

        JLabel title = new JLabel("Edit Transaksi");
        title.setFont(Theme.H2);
        title.setForeground(Theme.TEXT);
        title.setAlignmentX(Component.LEFT_ALIGNMENT);

        JPanel form = new JPanel(new GridBagLayout());
        form.setOpaque(false);
        form.setAlignmentX(Component.LEFT_ALIGNMENT);

        GridBagConstraints g = new GridBagConstraints();
        g.insets = new Insets(8, 0, 0, 10);
        g.fill   = GridBagConstraints.HORIZONTAL;
        g.anchor = GridBagConstraints.WEST;

        // Tipe
        g.gridx = 0; g.gridy = 0; g.weightx = 0;
        form.add(Theme.label("Tipe"), g);
        g.gridx = 1; g.weightx = 1;
        cbTipe = new JComboBox<>(new String[]{"pemasukan", "pengeluaran"});
        cbTipe.setSelectedItem(tipe.toLowerCase());
        cbTipe.addActionListener(e -> updateKat());
        form.add(cbTipe, g);

        // Kategori
        g.gridx = 0; g.gridy++; g.weightx = 0;
        form.add(Theme.label("Kategori"), g);
        g.gridx = 1; g.weightx = 1;
        cbKategori = new JComboBox<>();
        updateKat();
        cbKategori.setSelectedItem(kategori);
        form.add(cbKategori, g);

        // Nominal
        g.gridx = 0; g.gridy++; g.weightx = 0;
        form.add(Theme.label("Nominal"), g);
        g.gridx = 1; g.weightx = 1;
        tfNominal = Theme.inputField();
        tfNominal.setText(nominal);
        form.add(tfNominal, g);

        // Tanggal
        g.gridx = 0; g.gridy++; g.weightx = 0;
        form.add(Theme.label("Tanggal"), g);
        g.gridx = 1; g.weightx = 1;
        tfTanggal = Theme.inputField();
        tfTanggal.setText(tanggal);
        form.add(tfTanggal, g);

        // Catatan
        g.gridx = 0; g.gridy++; g.weightx = 0; g.anchor = GridBagConstraints.NORTHWEST;
        form.add(Theme.label("Catatan"), g);
        g.gridx = 1; g.weightx = 1; g.anchor = GridBagConstraints.WEST;
        taCatatan = new JTextArea(3, 0);
        taCatatan.setFont(Theme.BODY);
        taCatatan.setLineWrap(true);
        taCatatan.setText(catatan.equals("-") ? "" : catatan);
        JScrollPane sp = new JScrollPane(taCatatan);
        sp.setBorder(BorderFactory.createLineBorder(Theme.BORDER));
        form.add(sp, g);

        // Buttons
        JPanel btnRow = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        btnRow.setOpaque(false);
        btnRow.setAlignmentX(Component.LEFT_ALIGNMENT);

        JButton btnCancel = Theme.softButton("Batal");
        JButton btnSave   = Theme.primaryButton("Simpan");
        btnCancel.addActionListener(e -> dispose());
        btnSave.addActionListener(e   -> doSave());

        btnRow.add(btnCancel);
        btnRow.add(btnSave);

        root.add(title);
        root.add(Box.createVerticalStrut(16));
        root.add(form);
        root.add(Box.createVerticalStrut(18));
        root.add(btnRow);

        setContentPane(root);
    }

    private void updateKat() {
        String tipe = (String) cbTipe.getSelectedItem();
        cbKategori.removeAllItems();
        String[] cats = "pemasukan".equals(tipe)
                ? TransaksiService.KATEGORI_PEMASUKAN
                : TransaksiService.KATEGORI_PENGELUARAN;
        for (String c : cats) cbKategori.addItem(c);
    }

    private void doSave() {
        try {
            String tipe     = (String) cbTipe.getSelectedItem();
            String kategori = (String) cbKategori.getSelectedItem();
            long   nominal  = MoneyUtil.parse(tfNominal.getText());
            LocalDate tanggal;
            try {
                tanggal = LocalDate.parse(tfTanggal.getText().trim());
            } catch (Exception e) {
                JOptionPane.showMessageDialog(this, "Format tanggal salah. Contoh: 2025-01-15");
                return;
            }
            String catatan = taCatatan.getText().trim();

            boolean ok = TransaksiService.update(
                    transaksiId, user.getId(), tipe, kategori, nominal, tanggal, catatan);

            if (ok) {
                saved = true;
                JOptionPane.showMessageDialog(this, "✅ Transaksi berhasil diupdate.");
                dispose();
            } else {
                JOptionPane.showMessageDialog(this, "❌ Update gagal.");
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "⚠ " + ex.getMessage());
        }
    }

    public boolean isSaved() { return saved; }
}