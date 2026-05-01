package ui.components;

import theme.Theme;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

/**
 * JTable yang sudah didesain ulang:
 * - Zebra rows
 * - Hover highlight
 * - Auto color merah/hijau untuk kolom nominal
 * - Header bersih dengan separator bawah
 */
public class KumaTable extends JTable {

    private int     nominalColumn = -1;
    private int     hoveredRow    = -1;

    private static final Color ROW_EVEN  = Color.WHITE;
    private static final Color ROW_ODD   = new Color(0xFAFCFF);
    private static final Color ROW_HOVER = new Color(0xF0FDF4); // hijau sangat muda saat hover

    public KumaTable(DefaultTableModel model) {
        super(model);
        applyStyle();
        attachHover();
    }

    private void applyStyle() {
        setRowHeight(40);
        setShowGrid(false);
        setIntercellSpacing(new Dimension(0, 0));
        setFont(Theme.BODY);
        setSelectionBackground(Theme.PRIMARY_SOFT);
        setSelectionForeground(Theme.TEXT);
        setFillsViewportHeight(true);
        setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        setAutoCreateRowSorter(false);

        // Header
        JTableHeader header = getTableHeader();
        header.setFont(Theme.BODY_BOLD);
        header.setBackground(Theme.SURFACE);
        header.setForeground(Theme.TEXT_SEC);
        header.setPreferredSize(new Dimension(0, 40));
        header.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, Theme.BORDER));
        header.setReorderingAllowed(false);

        // Left-align header
        ((DefaultTableCellRenderer) header.getDefaultRenderer())
            .setHorizontalAlignment(SwingConstants.LEFT);

        // Custom cell renderer
        setDefaultRenderer(Object.class, new KumaTableCellRenderer());
    }

    private void attachHover() {
        addMouseMotionListener(new MouseAdapter() {
            @Override
            public void mouseMoved(MouseEvent e) {
                int row = rowAtPoint(e.getPoint());
                if (row != hoveredRow) {
                    hoveredRow = row;
                    repaint();
                }
            }
        });
        addMouseListener(new MouseAdapter() {
            @Override
            public void mouseExited(MouseEvent e) {
                hoveredRow = -1;
                repaint();
            }
        });
    }

    public void setNominalColumn(int col) {
        this.nominalColumn = col;
    }

    /** Hide kolom berdasarkan index (misal kolom ID) */
    public void hideColumn(int col) {
        TableColumn c = getColumnModel().getColumn(col);
        c.setMinWidth(0);
        c.setMaxWidth(0);
        c.setWidth(0);
        c.setPreferredWidth(0);
    }

    // ── Inner Renderer ───────────────────────────────────────────────────────
    private class KumaTableCellRenderer extends DefaultTableCellRenderer {

        @Override
        public Component getTableCellRendererComponent(
                JTable table, Object value, boolean isSelected,
                boolean hasFocus, int row, int col) {

            super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, col);

            setBorder(new EmptyBorder(0, 12, 0, 12));
            setFont(Theme.BODY);

            if (isSelected) {
                setBackground(Theme.PRIMARY_SOFT);
                setForeground(Theme.TEXT);
                return this;
            }

            // Row background: hover > even/odd
            if (row == hoveredRow) {
                setBackground(ROW_HOVER);
            } else {
                setBackground(row % 2 == 0 ? ROW_EVEN : ROW_ODD);
            }

            // Column-specific styling
            String s = value == null ? "" : value.toString();

            if (col == nominalColumn) {
                // Nominal: merah/hijau + bold + rata kanan
                if (s.startsWith("+")) {
                    setForeground(Theme.INCOME);
                } else if (s.startsWith("-")) {
                    setForeground(Theme.EXPENSE);
                } else {
                    setForeground(Theme.TEXT);
                }
                setFont(Theme.BODY_BOLD);
                setHorizontalAlignment(SwingConstants.RIGHT);
            } else {
                setForeground(Theme.TEXT);
                setHorizontalAlignment(SwingConstants.LEFT);
                setFont(Theme.BODY);
            }

            return this;
        }
    }
}