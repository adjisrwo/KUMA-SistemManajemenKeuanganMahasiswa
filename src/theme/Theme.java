package theme;

import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;

/**
 * KUMA Design System v3
 * Semua konstanta warna, font, spacing, dan factory method UI.
 */
public final class Theme {

    private Theme() {}

    // ── Backgrounds ──────────────────────────────────────────
    public static final Color BG        = new Color(0xF5F7FC);
    public static final Color CARD      = Color.WHITE;
    public static final Color SURFACE   = new Color(0xF1F5F9);
    public static final Color SURFACE2  = new Color(0xE2E8F0);

    // ── Text ─────────────────────────────────────────────────
    public static final Color TEXT      = new Color(0x0F172A);
    public static final Color TEXT_SEC  = new Color(0x475569);
    public static final Color MUTED     = new Color(0x64748B);
    public static final Color BORDER    = new Color(0xE2E8F0);

    // ── Sidebar (dark navy) ──────────────────────────────────
    public static final Color SIDEBAR_BG       = new Color(0x0C1226);
    public static final Color SIDEBAR_TEXT     = new Color(0x94A3B8);
    public static final Color SIDEBAR_HOVER    = new Color(0x1E293B);
    public static final Color SIDEBAR_ACTIVE   = new Color(0x1E293B);    // backward compat
    public static final Color SIDEBAR_ACTIVE_BG= new Color(0x162350);

    // ── Brand – Emerald ──────────────────────────────────────
    public static final Color PRIMARY       = new Color(0x059669);
    public static final Color PRIMARY_DARK  = new Color(0x047857);
    public static final Color PRIMARY_SOFT  = new Color(0xD1FAE5);
    public static final Color PRIMARY_LIGHT = new Color(0x6EE7B7);

    // ── Semantic ─────────────────────────────────────────────
    public static final Color INCOME       = new Color(0x059669);
    public static final Color INCOME_SOFT  = new Color(0xD1FAE5);
    public static final Color EXPENSE      = new Color(0xDC2626);
    public static final Color EXPENSE_SOFT = new Color(0xFEE2E2);
    public static final Color BALANCE      = new Color(0x2563EB);
    public static final Color BALANCE_SOFT = new Color(0xDBEAFE);
    public static final Color DANGER       = new Color(0xDC2626);
    public static final Color WARN_BG      = new Color(0xFFFBEB);
    public static final Color WARN_TEXT    = new Color(0x92400E);
    public static final Color INFO_BG      = new Color(0xEFF6FF);
    public static final Color INFO_TEXT    = new Color(0x1E40AF);

    // ── Gradients ────────────────────────────────────────────
    public static final Color[] GRAD_BALANCE = { new Color(0x1D4ED8), new Color(0x3B82F6) };
    public static final Color[] GRAD_INCOME  = { new Color(0x047857), new Color(0x10B981) };
    public static final Color[] GRAD_EXPENSE = { new Color(0xB91C1C), new Color(0xEF4444) };
    public static final Color[] GRAD_SIDEBAR = { new Color(0x111827),  new Color(0x1F2937)  };

    // ── Typography ───────────────────────────────────────────
    public static final Font H1         = ui(26, Font.BOLD);
    public static final Font H2         = ui(20, Font.BOLD);
    public static final Font H3         = ui(15, Font.BOLD);
    public static final Font H4         = ui(13, Font.BOLD);
    public static final Font BODY       = ui(13, Font.PLAIN);
    public static final Font BODY_BOLD  = ui(13, Font.BOLD);
    public static final Font SMALL      = ui(11, Font.PLAIN);
    public static final Font SMALL_BOLD = ui(11, Font.BOLD);
    public static final Font AMOUNT     = ui(22, Font.BOLD);
    public static final Font AMOUNT_LG  = ui(26, Font.BOLD);

    private static Font ui(int size, int style) {
        return new Font("Segoe UI", style, size);
    }

    // ── Component Factories ──────────────────────────────────

    public static JButton primaryButton(String text) {
        return makeBtn(text, PRIMARY, Color.WHITE);
    }

    public static JButton dangerButton(String text) {
        return makeBtn(text, DANGER, Color.WHITE);
    }

    public static JButton softButton(String text) {
        JButton b = new JButton(text);
        b.setFont(BODY);
        b.setForeground(TEXT_SEC);
        b.setBackground(CARD);
        b.setOpaque(true);
        b.setFocusPainted(false);
        b.setBorder(BorderFactory.createCompoundBorder(
            new LineBorder(BORDER, 1),
            new EmptyBorder(8, 16, 8, 16)));
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return b;
    }

    private static JButton makeBtn(String text, Color bg, Color fg) {
        JButton b = new JButton(text);
        b.setFont(BODY_BOLD);
        b.setForeground(fg);
        b.setBackground(bg);
        b.setOpaque(true);
        b.setFocusPainted(false);
        b.setBorderPainted(false);
        b.setBorder(new EmptyBorder(11, 22, 11, 22));
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return b;
    }

    public static JTextField inputField() {
        JTextField tf = new JTextField();
        styleInput(tf);
        return tf;
    }

    public static JPasswordField passwordField() {
        JPasswordField pf = new JPasswordField();
        styleInput(pf);
        return pf;
    }

    private static void styleInput(JComponent c) {
        c.setFont(BODY);
        c.setBackground(CARD);
        c.setForeground(TEXT);
        c.setBorder(BorderFactory.createCompoundBorder(
            new LineBorder(BORDER, 1),
            new EmptyBorder(10, 12, 10, 12)));
    }

    public static JLabel label(String text) {
        JLabel l = new JLabel(text);
        l.setFont(BODY_BOLD);
        l.setForeground(TEXT);
        return l;
    }

    public static JLabel muted(String text) {
        JLabel l = new JLabel(text);
        l.setFont(BODY);
        l.setForeground(MUTED);
        return l;
    }

    /**
     * Badge pill berwarna, cocok untuk label tipe transaksi.
     * Contoh: badge("Pemasukan", INCOME_SOFT, INCOME)
     */
    public static JLabel badge(String text, Color bg, Color fg) {
        JLabel l = new JLabel(text);
        l.setFont(SMALL_BOLD);
        l.setForeground(fg);
        l.setBackground(bg);
        l.setOpaque(true);
        l.setBorder(new EmptyBorder(3, 8, 3, 8));
        return l;
    }

    /** Separator horizontal tipis */
    public static JSeparator hSep() {
        JSeparator s = new JSeparator();
        s.setForeground(BORDER);
        s.setMaximumSize(new Dimension(Integer.MAX_VALUE, 1));
        return s;
    }
    
    /** ScrollPane tanpa border, scroll smooth */
    public static JScrollPane scrollPane(JComponent content) {
        JScrollPane sp = new JScrollPane(content);
        sp.setBorder(null);
        sp.getVerticalScrollBar().setUnitIncrement(16);
        sp.getViewport().setBackground(BG);
        return sp;
    }

    /** Apply global Swing UI properties */
    public static void applyGlobalUI() {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ignored) {}

        UIManager.put("Panel.background",       BG);
        UIManager.put("Button.font",            BODY);
        UIManager.put("Label.font",             BODY);
        UIManager.put("TextField.font",         BODY);
        UIManager.put("PasswordField.font",     BODY);
        UIManager.put("TextArea.font",          BODY);
        UIManager.put("ComboBox.font",          BODY);
        UIManager.put("Table.font",             BODY);
        UIManager.put("TableHeader.font",       BODY_BOLD);
        UIManager.put("TableHeader.background", SURFACE);
        UIManager.put("TableHeader.foreground", TEXT_SEC);
        UIManager.put("TabbedPane.font",        BODY_BOLD);
        UIManager.put("OptionPane.messageFont", BODY);
        UIManager.put("OptionPane.buttonFont",  BODY_BOLD);
        UIManager.put("ToolTip.font",           SMALL);
        UIManager.put("ToolTip.background",     new Color(0x1E293B));
        UIManager.put("ToolTip.foreground",     Color.WHITE);
        UIManager.put("ToolTip.border",
            BorderFactory.createCompoundBorder(
                new LineBorder(new Color(0x334155), 1),
                new EmptyBorder(5, 10, 5, 10)));

        System.setProperty("swing.aatext", "true");
        System.setProperty("awt.useSystemAAFontSettings", "on");
    }
}