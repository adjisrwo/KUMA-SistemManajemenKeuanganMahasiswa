package ui.components;

import theme.Theme;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

public class SidebarButton extends JPanel {

    private boolean active = false;
    private boolean hovered = false;

    private final JLabel iconLabel;
    private final JLabel textLabel;
    private final Runnable action;

    public SidebarButton(String icon, String text, Runnable action) {
        this.action = action;

        setLayout(new BorderLayout());
        setOpaque(false);
        setCursor(new Cursor(Cursor.HAND_CURSOR));
        setMaximumSize(new Dimension(Integer.MAX_VALUE, 50));
        setPreferredSize(new Dimension(200, 50));

        JPanel content = new JPanel(new FlowLayout(FlowLayout.LEFT, 14, 12));
        content.setOpaque(false);
        content.setBorder(new EmptyBorder(0, 14, 0, 0));

        iconLabel = new JLabel(icon);
        iconLabel.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 16));
        iconLabel.setForeground(Theme.SIDEBAR_TEXT);

        textLabel = new JLabel(text);
        textLabel.setFont(Theme.BODY);
        textLabel.setForeground(Theme.SIDEBAR_TEXT);

        content.add(iconLabel);
        content.add(textLabel);

        add(content, BorderLayout.CENTER);

        MouseAdapter mouseHandler = new MouseAdapter() {

            @Override
            public void mouseEntered(MouseEvent e) {
                hovered = true;
                repaint();
            }

            @Override
            public void mouseExited(MouseEvent e) {
                hovered = false;
                repaint();
            }

            @Override
            public void mouseClicked(MouseEvent e) {
                if (action != null) {
                    action.run();
                }
            }
        };

        addMouseListener(mouseHandler);
        content.addMouseListener(mouseHandler);
        iconLabel.addMouseListener(mouseHandler);
        textLabel.addMouseListener(mouseHandler);
    }

    public void setActive(boolean active) {
        this.active = active;
        repaint();
    }

    public boolean isActive() {
        return active;
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();

        g2.setRenderingHint(
                RenderingHints.KEY_ANTIALIASING,
                RenderingHints.VALUE_ANTIALIAS_ON
        );

        int width = getWidth();
        int height = getHeight();

        if (active) {
            g2.setColor(Theme.SIDEBAR_HOVER);
            g2.fillRoundRect(10, 4, width - 20, height - 8, 14, 14);

            g2.setColor(Theme.PRIMARY);
            g2.fillRoundRect(0, 12, 5, height - 24, 5, 5);

            iconLabel.setForeground(Color.WHITE);
            textLabel.setForeground(Color.WHITE);
            textLabel.setFont(Theme.BODY_BOLD);

        } else if (hovered) {
            g2.setColor(new Color(0,0,0,30));
            g2.fillRoundRect(12, 6, width - 20, height - 8, 14, 14);

            iconLabel.setForeground(Color.WHITE);
            textLabel.setForeground(Color.WHITE);

        } else {
            iconLabel.setForeground(Theme.SIDEBAR_TEXT);
            textLabel.setForeground(Theme.SIDEBAR_TEXT);
            textLabel.setFont(Theme.BODY);
        }

        g2.dispose();
        super.paintComponent(g);
    }
}