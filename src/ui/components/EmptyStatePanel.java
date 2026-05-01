package ui.components;

import theme.Theme;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

/**
 * Panel "Empty State" yang ditampilkan saat data kosong.
 *
 * Cara pakai:
 *   panel.add(new EmptyStatePanel("📋", "Belum ada transaksi",
 *       "Tambahkan transaksi pertama kamu", actionBtn));
 */
public class EmptyStatePanel extends JPanel {

    public EmptyStatePanel(String emoji, String title, String subtitle) {
        this(emoji, title, subtitle, null);
    }

    public EmptyStatePanel(String emoji, String title, String subtitle, JButton actionBtn) {
        setLayout(new GridBagLayout());
        setBackground(Theme.BG);
        setBorder(new EmptyBorder(40, 20, 40, 20));

        JPanel inner = new JPanel();
        inner.setOpaque(false);
        inner.setLayout(new BoxLayout(inner, BoxLayout.Y_AXIS));

        // Emoji / icon besar
        JLabel emojiLbl = new JLabel(emoji);
        emojiLbl.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 56));
        emojiLbl.setAlignmentX(Component.CENTER_ALIGNMENT);
        emojiLbl.setForeground(Theme.SURFACE2);

        // Container abu-abu untuk emoji
        JPanel emojiBox = new JPanel(new GridBagLayout());
        emojiBox.setBackground(Theme.SURFACE);
        emojiBox.setPreferredSize(new Dimension(100, 100));
        emojiBox.setMaximumSize(new Dimension(100, 100));
        emojiBox.setMinimumSize(new Dimension(100, 100));
        emojiBox.setBorder(new EmptyBorder(0, 0, 0, 0));
        emojiBox.setAlignmentX(Component.CENTER_ALIGNMENT);
        emojiBox.add(emojiLbl);

        JLabel titleLbl = new JLabel(title);
        titleLbl.setFont(Theme.H3);
        titleLbl.setForeground(Theme.TEXT);
        titleLbl.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel subLbl = new JLabel(subtitle);
        subLbl.setFont(Theme.BODY);
        subLbl.setForeground(Theme.MUTED);
        subLbl.setAlignmentX(Component.CENTER_ALIGNMENT);

        inner.add(emojiBox);
        inner.add(Box.createVerticalStrut(20));
        inner.add(titleLbl);
        inner.add(Box.createVerticalStrut(8));
        inner.add(subLbl);

        if (actionBtn != null) {
            actionBtn.setAlignmentX(Component.CENTER_ALIGNMENT);
            inner.add(Box.createVerticalStrut(20));
            inner.add(actionBtn);
        }

        add(inner);
    }
}