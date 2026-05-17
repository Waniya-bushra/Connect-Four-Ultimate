package gui;

import utils.ThemeColors;
import java.awt.*;
import java.awt.event.*;
import javax.swing.*;

/**
 * Factory and helper methods for building polished custom-painted Swing controls.
 */
public final class UIHelper {

    private UIHelper() {}

    /** Creates a stylish rounded button. */
    public static JButton makeButton(String text, ThemeColors tc) {
        JButton btn = new JButton(text) {
            private boolean hovered = false;

            {
                addMouseListener(new MouseAdapter() {
                    public void mouseEntered(MouseEvent e) { hovered = true;  repaint(); }
                    public void mouseExited (MouseEvent e) { hovered = false; repaint(); }
                });
                setOpaque(false);
                setContentAreaFilled(false);
                setBorderPainted(false);
                setFocusPainted(false);
                setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
                setFont(Constants.FONT_HEADER);
                setForeground(tc.textPrimary);
                setPreferredSize(new Dimension(220, 48));
            }

            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                Color base = hovered ? tc.accent : tc.board;
                g2.setColor(base);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 16, 16);
                g2.setColor(tc.boardBorder);
                g2.setStroke(new BasicStroke(1.5f));
                g2.drawRoundRect(0, 0, getWidth()-1, getHeight()-1, 16, 16);
                g2.dispose();
                super.paintComponent(g);
            }
        };
        // Ensure font is accessible inside the anonymous class via outer static reference
        btn.setFont(new Font("Segoe UI", Font.BOLD, 16));
        btn.setForeground(tc.textPrimary);
        return btn;
    }

    /** Constant reference accessible from anonymous inner class. */
    private static final Font FONT_HEADER = new Font("Segoe UI", Font.BOLD, 16);

    /** Draws a glow ring around a disc. */
    public static void drawGlow(Graphics2D g2, int x, int y, int w, int h, Color color) {
        for (int i = 6; i >= 1; i--) {
            g2.setColor(new Color(color.getRed(), color.getGreen(), color.getBlue(),
                                  30 * (7 - i)));
            g2.setStroke(new BasicStroke(i * 2f));
            g2.drawOval(x - i, y - i, w + i * 2, h + i * 2);
        }
        g2.setStroke(new BasicStroke(1f));
    }

    /** Renders text with a subtle drop-shadow. */
    public static void drawShadowText(Graphics2D g2, String text, int x, int y,
                                      Color textColor, Color shadowColor) {
        g2.setColor(shadowColor);
        g2.drawString(text, x + 2, y + 2);
        g2.setColor(textColor);
        g2.drawString(text, x, y);
    }
}
