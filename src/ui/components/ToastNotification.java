package ui.components;

import theme.Theme;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.geom.RoundRectangle2D;

/**
 * Toast notification yang muncul di pojok kanan bawah window.
 *
 * Cara pakai:
 *   ToastNotification.show(frame, "Transaksi berhasil disimpan!", ToastNotification.Type.SUCCESS);
 */
public class ToastNotification extends JWindow {

    public enum Type { SUCCESS, ERROR, WARNING, INFO }

    private static final int   WIDTH   = 320;
    private static final int   HEIGHT  = 56;
    private static final int   RADIUS  = 12;
    private static final int   MARGIN  = 20;

    private final Color bgColor;
    private final Color accentColor;
    private final String message;

    private ToastNotification(Window owner, String message, Type type) {
        super(owner);
        this.message = message;

        switch (type) {
            case SUCCESS -> { bgColor = new Color(0xF0FDF4); accentColor = Theme.INCOME; }
            case ERROR   -> { bgColor = new Color(0xFFF1F2); accentColor = Theme.EXPENSE; }
            case WARNING -> { bgColor = Theme.WARN_BG;        accentColor = new Color(0xD97706); }
            default      -> { bgColor = Theme.INFO_BG;        accentColor = Theme.BALANCE; }
        }

        setSize(WIDTH, HEIGHT);
        setAlwaysOnTop(true);
        setBackground(new Color(0, 0, 0, 0));

        JPanel panel = new JPanel(new BorderLayout(10, 0)) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                                    RenderingHints.VALUE_ANTIALIAS_ON);
                // shadow
                g2.setColor(new Color(0, 0, 0, 20));
                g2.fill(new RoundRectangle2D.Float(2, 4, getWidth()-4, getHeight()-4, RADIUS, RADIUS));
                // background
                g2.setColor(bgColor);
                g2.fill(new RoundRectangle2D.Float(0, 0, getWidth()-2, getHeight()-4, RADIUS, RADIUS));
                // accent bar kiri
                g2.setColor(accentColor);
                g2.fillRoundRect(0, 0, 4, getHeight()-4, 4, 4);
                g2.dispose();
                super.paintComponent(g);
            }
        };
        panel.setOpaque(false);
        panel.setBorder(new EmptyBorder(10, 18, 10, 16));

        // Icon berdasarkan type
        String icon = switch (type) {
            case SUCCESS -> "✓";
            case ERROR   -> "✕";
            case WARNING -> "⚠";
            default      -> "ℹ";
        };

        JLabel iconLbl = new JLabel(icon);
        iconLbl.setFont(new Font("Segoe UI", Font.BOLD, 16));
        iconLbl.setForeground(accentColor);
        iconLbl.setPreferredSize(new Dimension(20, 20));

        JLabel msgLbl = new JLabel(message);
        msgLbl.setFont(Theme.BODY);
        msgLbl.setForeground(Theme.TEXT);

        panel.add(iconLbl, BorderLayout.WEST);
        panel.add(msgLbl, BorderLayout.CENTER);

        setContentPane(panel);
    }

    /**
     * Tampilkan toast selama 3 detik lalu hilang otomatis.
     *
     * @param owner   Frame/window pemilik
     * @param message Pesan yang ditampilkan
     * @param type    Tipe toast (SUCCESS, ERROR, WARNING, INFO)
     */
    public static void show(Window owner, String message, Type type) {
        SwingUtilities.invokeLater(() -> {
            ToastNotification toast = new ToastNotification(owner, message, type);

            // Posisi: pojok kanan bawah window owner
            if (owner != null) {
                int x = owner.getX() + owner.getWidth()  - WIDTH  - MARGIN;
                int y = owner.getY() + owner.getHeight() - HEIGHT - MARGIN;
                toast.setLocation(x, y);
            }

            toast.setVisible(true);

            // Auto-dismiss setelah 3 detik
            Timer timer = new Timer(3000, e -> {
                toast.setVisible(false);
                toast.dispose();
            });
            timer.setRepeats(false);
            timer.start();
        });
    }

    /** Shortcut untuk success toast */
    public static void success(Window owner, String msg) {
        show(owner, msg, Type.SUCCESS);
    }

    /** Shortcut untuk error toast */
    public static void error(Window owner, String msg) {
        show(owner, msg, Type.ERROR);
    }

    /** Shortcut untuk warning toast */
    public static void warning(Window owner, String msg) {
        show(owner, msg, Type.WARNING);
    }
}