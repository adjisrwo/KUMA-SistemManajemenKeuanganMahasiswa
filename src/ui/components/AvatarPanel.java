package ui.components;

import theme.Theme;

import javax.swing.*;
import java.awt.*;
import java.awt.geom.Ellipse2D;
import java.awt.image.BufferedImage;
import java.io.File;
import javax.imageio.ImageIO;

/**
 * Avatar lingkaran dengan fallback ke inisial nama.
 *
 * Cara pakai:
 *   AvatarPanel av = new AvatarPanel(user.getInitial(), user.getPhotoPath(), 64);
 *   av.updatePhoto("/path/foto.jpg");
 */
public class AvatarPanel extends JPanel {

    private final int    size;
    private String       initial;
    private BufferedImage photo;

    // Warna gradient per inisial
    private static final Color[][] AVATAR_COLORS = {
        { new Color(0x059669), new Color(0x10B981) },  // hijau
        { new Color(0x2563EB), new Color(0x3B82F6) },  // biru
        { new Color(0x7C3AED), new Color(0xA78BFA) },  // ungu
        { new Color(0xD97706), new Color(0xFBBF24) },  // kuning
        { new Color(0xDC2626), new Color(0xF87171) },  // merah
        { new Color(0x0891B2), new Color(0x22D3EE) },  // cyan
    };

    public AvatarPanel(String initial, String photoPath, int size) {
        this.size    = size;
        this.initial = (initial != null && !initial.isBlank()) ? initial.toUpperCase() : "?";
        setOpaque(false);
        setPreferredSize(new Dimension(size, size));
        setMinimumSize(new Dimension(size, size));
        setMaximumSize(new Dimension(size, size));

        if (photoPath != null && !photoPath.isBlank()) {
            loadPhoto(photoPath);
        }
    }

    /** Update photo dari path baru */
    public void updatePhoto(String photoPath) {
        if (photoPath != null && !photoPath.isBlank()) {
            loadPhoto(photoPath);
        } else {
            this.photo = null;
        }
        repaint();
    }

    /** Update inisial saat nama berubah */
    public void updateInitial(String newInitial) {
        this.initial = (newInitial != null && !newInitial.isBlank())
                       ? newInitial.substring(0, 1).toUpperCase() : "?";
        repaint();
    }

    private void loadPhoto(String path) {
        try {
            File f = new File(path);
            if (f.exists() && f.isFile()) {
                BufferedImage raw = ImageIO.read(f);
                if (raw != null) {
                    // Scale proportionally, crop to square
                    int dim = Math.min(raw.getWidth(), raw.getHeight());
                    int ox  = (raw.getWidth()  - dim) / 2;
                    int oy  = (raw.getHeight() - dim) / 2;
                    raw = raw.getSubimage(ox, oy, dim, dim);

                    // Scale to target size
                    Image scaled = raw.getScaledInstance(size, size, Image.SCALE_SMOOTH);
                    BufferedImage out = new BufferedImage(size, size, BufferedImage.TYPE_INT_ARGB);
                    Graphics2D g2 = out.createGraphics();
                    g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION,
                                        RenderingHints.VALUE_INTERPOLATION_BICUBIC);
                    g2.drawImage(scaled, 0, 0, null);
                    g2.dispose();
                    this.photo = out;
                }
            }
        } catch (Exception e) {
            System.err.println("[AvatarPanel] Gagal load foto: " + e.getMessage());
            this.photo = null;
        }
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_RENDERING,    RenderingHints.VALUE_RENDER_QUALITY);

        Ellipse2D clip = new Ellipse2D.Float(0, 0, size, size);

        if (photo != null) {
            // Foto: clip lingkaran
            g2.setClip(clip);
            g2.drawImage(photo, 0, 0, size, size, null);
            g2.setClip(null);
        } else {
            // Fallback: gradient + inisial
            Color[] colors = pickColors(initial);
            GradientPaint gp = new GradientPaint(0, 0, colors[0], size, size, colors[1]);
            g2.setPaint(gp);
            g2.fill(clip);

            // Inisial
            g2.setColor(Color.WHITE);
            float fontSize = size * 0.38f;
            g2.setFont(new Font("Segoe UI", Font.BOLD, (int) fontSize));
            FontMetrics fm = g2.getFontMetrics();
            int tx = (size - fm.stringWidth(initial)) / 2;
            int ty = (size - fm.getHeight()) / 2 + fm.getAscent();
            g2.drawString(initial, tx, ty);
        }

        // Ring tipis
        g2.setColor(new Color(255, 255, 255, 60));
        g2.setStroke(new BasicStroke(1.5f));
        g2.draw(new Ellipse2D.Float(0.75f, 0.75f, size - 1.5f, size - 1.5f));

        g2.dispose();
    }

    private Color[] pickColors(String init) {
        if (init == null || init.isEmpty()) return AVATAR_COLORS[0];
        int idx = (init.charAt(0) - 'A' + 26) % AVATAR_COLORS.length;
        return AVATAR_COLORS[Math.abs(idx) % AVATAR_COLORS.length];
    }
}