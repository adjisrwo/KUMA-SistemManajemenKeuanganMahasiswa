package ui.components;

import theme.Theme;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.geom.RoundRectangle2D;

/**
 * Panel kartu dengan rounded corner + optional shadow.
 * Menggantikan panel + lineBorder lama.
 */
public class KumaCard extends JPanel {

    private final int     radius;
    private final boolean shadow;
    private Color         bgOverride;

    public KumaCard() {
        this(12, true);
    }

    public KumaCard(int radius, boolean shadow) {
        this.radius = radius;
        this.shadow = shadow;
        setOpaque(false);
        setLayout(new BorderLayout());
        // Padding kompensasi shadow
        int pad = shadow ? 4 : 0;
        setBorder(new EmptyBorder(pad, pad, pad + 2, pad + 2));
    }

    @Override
    public void setBackground(Color bg) {
        this.bgOverride = bg;
        repaint();
    }

    @Override
    public Color getBackground() {
        return bgOverride != null ? bgOverride : Theme.CARD;
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        int s  = shadow ? 3 : 0;
        int x  = s / 2, y = s / 2;
        int w  = getWidth()  - s - 1;
        int h  = getHeight() - s - 2;

        if (shadow) {
            for (int i = s; i >= 1; i--) {
                float alpha = 0.04f * (s - i + 1);
                g2.setColor(new Color(0f, 0f, 0f, alpha));
                g2.fill(new RoundRectangle2D.Float(x+i, y+i, w-i, h-i, radius+i, radius+i));
            }
        }

        g2.setColor(getBackground());
        g2.fill(new RoundRectangle2D.Float(x, y, w, h, radius, radius));

        g2.setColor(Theme.BORDER);
        g2.setStroke(new BasicStroke(0.8f));
        g2.draw(new RoundRectangle2D.Float(x+0.5f, y+0.5f, w-1, h-1, radius, radius));

        g2.dispose();
        super.paintComponent(g);
    }

    /** Factory: card dengan padding internal */
    public static KumaCard withPadding(int v, int h) {
        KumaCard c = new KumaCard();
        c.setBorder(BorderFactory.createCompoundBorder(
            c.getBorder(),
            new EmptyBorder(v, h, v, h)));
        return c;
    }

    /** Factory: card flat (tanpa shadow) */
    public static KumaCard flat() {
        return new KumaCard(10, false);
    }
}