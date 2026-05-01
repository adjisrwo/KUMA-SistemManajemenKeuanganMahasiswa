package ui.components;

import theme.Theme;
import util.MoneyUtil;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.geom.RoundRectangle2D;

/**
 * Kartu statistik dengan gradient background untuk Dashboard.
 * Konstruktor mendukung ImageIcon (backward compat) dan tanpa icon.
 */
public class StatCard extends JPanel {

    private final JLabel amountLabel;
    private final JLabel changeLabel;

    /** Konstruktor dengan ImageIcon (backward-compatible dengan DashboardFrame lama) */
    public StatCard(ImageIcon icon, String title, Color[] gradient) {
        setLayout(new BorderLayout());
        setOpaque(false);
        setPreferredSize(new Dimension(250, 140));

        JPanel inner = buildInner(gradient);
        inner.setOpaque(false);
        inner.setBorder(new EmptyBorder(20, 22, 18, 22));

        // Header row
        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        top.setOpaque(false);

        if (icon != null) {
            Image scaled = icon.getImage().getScaledInstance(24, 24, Image.SCALE_SMOOTH);
            JLabel iconLbl = new JLabel(new ImageIcon(scaled));
            top.add(iconLbl);
        }

        JLabel titleLbl = new JLabel(title);
        titleLbl.setForeground(new Color(255, 255, 255, 200));
        titleLbl.setFont(Theme.BODY_BOLD);
        top.add(titleLbl);

        // Amount
        amountLabel = new JLabel("Rp 0");
        amountLabel.setForeground(Color.WHITE);
        amountLabel.setFont(Theme.AMOUNT);
        amountLabel.setBorder(new EmptyBorder(8, 0, 4, 0));

        // Change label (opsional, subteks di bawah amount)
        changeLabel = new JLabel(" ");
        changeLabel.setForeground(new Color(255, 255, 255, 150));
        changeLabel.setFont(Theme.SMALL);

        JPanel mid = new JPanel();
        mid.setOpaque(false);
        mid.setLayout(new BoxLayout(mid, BoxLayout.Y_AXIS));
        mid.add(amountLabel);
        mid.add(changeLabel);

        inner.add(top, BorderLayout.NORTH);
        inner.add(mid, BorderLayout.CENTER);

        add(inner, BorderLayout.CENTER);
    }

    private JPanel buildInner(Color[] gradient) {
        return new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                                    RenderingHints.VALUE_ANTIALIAS_ON);
                int w = getWidth(), h = getHeight();

                // Shadow
                for (int i = 6; i >= 1; i--) {
                    float alpha = 0.05f * (7 - i);
                    g2.setColor(new Color(0f, 0f, 0f, alpha));
                    g2.fill(new RoundRectangle2D.Float(i, i+2, w-i*2, h-i*2-2, 20, 20));
                }

                // Gradient fill
                GradientPaint gp = new GradientPaint(0, 0, gradient[0], w, h, gradient[1]);
                g2.setPaint(gp);
                g2.fill(new RoundRectangle2D.Float(0, 0, w-2, h-4, 20, 20));

                // Shimmer overlay atas
                GradientPaint shimmer = new GradientPaint(
                    0, 0, new Color(255,255,255,30),
                    0, h/2f, new Color(255,255,255,0));
                g2.setPaint(shimmer);
                g2.fill(new RoundRectangle2D.Float(0, 0, w-2, h/2f, 20, 20));

                g2.dispose();
            }
        };
    }

    public void setAmount(long amount) {
        amountLabel.setText(MoneyUtil.rupiah(amount));
    }

    public void setChangeText(String text) {
        changeLabel.setText(text != null ? text : " ");
    }
}