package ui;

import model.Transaksi;
import model.User;
import service.TransaksiService;
import theme.Theme;
import util.DateUtil;
import util.MoneyUtil;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.*;
import java.awt.*;
import java.time.LocalDate;
import java.util.List;

public class RiwayatPanel extends JPanel {

    private final User          user;
    private final DashboardFrame frame;

    private JComboBox<String>   cbFilterBulan;
    private JComboBox<String>   cbFilterTipe;
    private JTextField          tfSearch;
    private JLabel              lblStatus;

    private DefaultTableModel   tableModel;
    private JTable              table;
    private TableRowSorter<DefaultTableModel> sorter;

    // Data cache
    private List<Transaksi> currentData;

    public RiwayatPanel(User user, DashboardFrame frame) {
        this.user  = user;
        this.frame = frame;

        setLayout(new BorderLayout(0, 0));
        setBackground(Theme.BG);

        add(buildHeader(), BorderLayout.NORTH);
        add(buildContent(), BorderLayout.CENTER);

        loadData();
    }

    private JPanel buildHeader() {
        JPanel p = new JPanel(new BorderLayout());
        p.setBackground(Theme.BG);
        p.setBorder(new EmptyBorder(22, 24, 10, 24));

        JLabel title = new JLabel("Riwayat Transaksi 📋");
        title.setFont(Theme.H1);
        title.setForeground(Theme.TEXT);
        JLabel sub = Theme.muted("Semua transaksi tercatat di sini. Klik baris untuk edit/hapus.");
        p.add(title, BorderLayout.NORTH);
        p.add(sub, BorderLayout.SOUTH);
        return p;
    }

    private JPanel buildContent() {
        JPanel p = new JPanel(new BorderLayout(0, 12));
        p.setBackground(Theme.BG);
        p.setBorder(new EmptyBorder(0, 24, 24, 24));

        // Toolbar
        JPanel toolbar = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        toolbar.setOpaque(false);

        // Filter bulan
        String[] bulanOpts = buildBulanOptions();
        cbFilterBulan = new JComboBox<>(bulanOpts);
        cbFilterBulan.setFont(Theme.BODY);
        cbFilterBulan.setToolTipText("Filter bulan");
        cbFilterBulan.addActionListener(e -> loadData());

        // Filter tipe
        cbFilterTipe = new JComboBox<>(new String[]{"Semua", "Pemasukan", "Pengeluaran"});
        cbFilterTipe.setFont(Theme.BODY);
        cbFilterTipe.addActionListener(e -> applyFilter());

        // Search
        tfSearch = Theme.inputField();
        tfSearch.setPreferredSize(new Dimension(180, 34));
        tfSearch.setToolTipText("Cari keterangan/kategori...");
        tfSearch.getDocument().addDocumentListener(new DocumentListener() {
            @Override public void insertUpdate(DocumentEvent e) { applyFilter(); }
            @Override public void removeUpdate(DocumentEvent e)  { applyFilter(); }
            @Override public void changedUpdate(DocumentEvent e) { applyFilter(); }
        });

        JButton btnEdit  = Theme.softButton("✏ Edit");
        JButton btnHapus = Theme.dangerButton("🗑 Hapus");
        btnEdit.addActionListener(e  -> editSelected());
        btnHapus.addActionListener(e -> hapusSelected());

        toolbar.add(Theme.muted("Bulan:"));
        toolbar.add(cbFilterBulan);
        toolbar.add(Theme.muted("Tipe:"));
        toolbar.add(cbFilterTipe);
        toolbar.add(Theme.muted("Cari:"));
        toolbar.add(tfSearch);
        toolbar.add(Box.createHorizontalStrut(8));
        toolbar.add(btnEdit);
        toolbar.add(btnHapus);

        // Table
        String[] cols = {"ID", "Tanggal", "Tipe", "Kategori", "Nominal", "Catatan"};
        tableModel = new DefaultTableModel(cols, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };

        table = new JTable(tableModel);
        table.setRowHeight(34);
        table.setShowGrid(false);
        table.setIntercellSpacing(new Dimension(0, 0));
        table.setFont(Theme.BODY);
        table.getTableHeader().setFont(Theme.BODY_BOLD);
        table.getTableHeader().setBackground(Theme.SURFACE);
        table.getTableHeader().setBorder(BorderFactory.createEmptyBorder());
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        // Hide ID column
        table.getColumnModel().getColumn(0).setMinWidth(0);
        table.getColumnModel().getColumn(0).setMaxWidth(0);
        table.getColumnModel().getColumn(0).setWidth(0);

        // Custom renderer
        table.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable tbl, Object val,
                    boolean sel, boolean foc, int row, int col) {
                super.getTableCellRendererComponent(tbl, val, sel, foc, row, col);
                if (!sel) {
                    setBackground(row % 2 == 0 ? Color.WHITE : Theme.SURFACE);
                    String s = val == null ? "" : val.toString();
                    if (col == 2) { // Tipe
                        setForeground("pemasukan".equalsIgnoreCase(s) ? Theme.INCOME : Theme.EXPENSE);
                        setFont(Theme.BODY_BOLD);
                    } else if (col == 4) { // Nominal
                        setForeground(s.startsWith("+") ? Theme.INCOME : Theme.EXPENSE);
                        setHorizontalAlignment(SwingConstants.RIGHT);
                        setFont(Theme.BODY_BOLD);
                    } else {
                        setForeground(Theme.TEXT);
                        setHorizontalAlignment(SwingConstants.LEFT);
                        setFont(Theme.BODY);
                    }
                }
                setBorder(new EmptyBorder(0, 10, 0, 10));
                return this;
            }
        });

        sorter = new TableRowSorter<>(tableModel);
        table.setRowSorter(sorter);

        // Double click = edit
        table.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override public void mouseClicked(java.awt.event.MouseEvent e) {
                if (e.getClickCount() == 2) editSelected();
            }
        });

        JScrollPane sp = new JScrollPane(table);
        sp.setBorder(BorderFactory.createLineBorder(Theme.BORDER));

        // Status bar
        lblStatus = Theme.muted(" ");
        lblStatus.setBorder(new EmptyBorder(4, 4, 0, 0));

        p.add(toolbar, BorderLayout.NORTH);
        p.add(sp, BorderLayout.CENTER);
        p.add(lblStatus, BorderLayout.SOUTH);
        return p;
    }

    private String[] buildBulanOptions() {
        LocalDate now = LocalDate.now();
        String[] opts = new String[13];
        opts[0] = "Semua";
        for (int i = 0; i < 12; i++) {
            LocalDate d = now.minusMonths(i);
            opts[i + 1] = d.getYear() + "-" + String.format("%02d", d.getMonthValue());
        }
        return opts;
    }

    public final void loadData() {
        try {
            String bulan = (String) cbFilterBulan.getSelectedItem();
            if ("Semua".equals(bulan)) {
                currentData = TransaksiService.getAll(user.getId());
            } else {
                int tahun   = Integer.parseInt(bulan.substring(0, 4));
                int bulanNo = Integer.parseInt(bulan.substring(5));
                currentData = TransaksiService.getByBulan(user.getId(), tahun, bulanNo);
            }
            populateTable(currentData);
            applyFilter();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Gagal memuat riwayat: " + ex.getMessage());
        }
    }

    private void populateTable(List<Transaksi> list) {
        tableModel.setRowCount(0);
        for (Transaksi t : list) {
            String nom = (t.isPemasukan() ? "+" : "-") + MoneyUtil.rupiah(t.getNominal());
            tableModel.addRow(new Object[]{
                t.getId(),
                DateUtil.toDisplay(t.getTanggal()),
                t.getTipe(),
                t.getKategori(),
                nom,
                t.getCatatan().isBlank() ? "-" : t.getCatatan()
            });
        }
        updateStatus();
    }

    private void applyFilter() {
        String tipe   = (String) cbFilterTipe.getSelectedItem();
        String keyword= tfSearch.getText().trim();

        List<RowFilter<Object, Object>> filters = new java.util.ArrayList<>();

        if (!"Semua".equals(tipe)) {
            filters.add(RowFilter.regexFilter("(?i)" + tipe, 2));
        }
        if (!keyword.isEmpty()) {
            filters.add(RowFilter.regexFilter("(?i)" +
                    java.util.regex.Pattern.quote(keyword)));
        }

        if (filters.isEmpty()) {
            sorter.setRowFilter(null);
        } else if (filters.size() == 1) {
            sorter.setRowFilter(filters.get(0));
        } else {
            sorter.setRowFilter(RowFilter.andFilter(filters));
        }
        updateStatus();
    }

    private void updateStatus() {
        int total = table.getRowCount();
        long sumIn = 0, sumOut = 0;
        for (int i = 0; i < tableModel.getRowCount(); i++) {
            String s = tableModel.getValueAt(i, 4).toString();
            long val = MoneyUtil.parse(s.replaceAll("[+\\-]", ""));
            if (s.startsWith("+")) sumIn  += val;
            else                   sumOut += val;
        }
        lblStatus.setText("Tampil: " + total + " transaksi   |   " +
                "Pemasukan: " + MoneyUtil.rupiah(sumIn) +
                "   Pengeluaran: " + MoneyUtil.rupiah(sumOut) +
                "   Saldo: " + MoneyUtil.rupiah(sumIn - sumOut));
    }

    private void hapusSelected() {
        int viewRow = table.getSelectedRow();
        if (viewRow < 0) { showInfo("Pilih transaksi yang ingin dihapus."); return; }
        int modelRow = table.convertRowIndexToModel(viewRow);
        int id = Integer.parseInt(tableModel.getValueAt(modelRow, 0).toString());

        int confirm = JOptionPane.showConfirmDialog(this,
                "Yakin mau hapus transaksi ini?", "Konfirmasi Hapus",
                JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        if (confirm != JOptionPane.YES_OPTION) return;

        try {
            boolean ok = TransaksiService.hapus(id, user.getId());
            if (ok) {
                JOptionPane.showMessageDialog(this, "✅ Transaksi berhasil dihapus.");
                loadData();
                frame.refreshDashboard();
            } else {
                showInfo("Transaksi tidak ditemukan.");
            }
        } catch (Exception ex) {
            showInfo("Gagal hapus: " + ex.getMessage());
        }
    }

    private void editSelected() {
        int viewRow = table.getSelectedRow();
        if (viewRow < 0) { showInfo("Pilih transaksi yang ingin diedit."); return; }
        int modelRow = table.convertRowIndexToModel(viewRow);

        int    id       = Integer.parseInt(tableModel.getValueAt(modelRow, 0).toString());
        String tanggal  = tableModel.getValueAt(modelRow, 1).toString();
        String tipe     = tableModel.getValueAt(modelRow, 2).toString();
        String kategori = tableModel.getValueAt(modelRow, 3).toString();
        String nominal  = tableModel.getValueAt(modelRow, 4).toString().replaceAll("[+\\-]", "").replace("Rp ", "").replace(".", "");
        String catatan  = tableModel.getValueAt(modelRow, 5).toString();

        EditTransaksiDialog dlg = new EditTransaksiDialog(
                SwingUtilities.getWindowAncestor(this),
                user, id, tipe, kategori, nominal, tanggal.replace(" ", "-"), catatan
        );
        dlg.setVisible(true);

        if (dlg.isSaved()) {
            loadData();
            frame.refreshDashboard();
        }
    }

    private void showInfo(String msg) {
        JOptionPane.showMessageDialog(this, msg, "Info", JOptionPane.INFORMATION_MESSAGE);
    }
}