package bayadbuddy.ui;

import bayadbuddy.model.BillStatus;
import bayadbuddy.model.Priority;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

/** Central colors/fonts + small widget factories so every page looks consistent. */
public final class Theme {
    private Theme() {}
    public static final Color BG = new Color(0xEFFBF4), TEAL = new Color(0x0B9488), TEAL_LIGHT = new Color(0xE2F3F0),
            INK = new Color(0x0F1B2D), MUTED = new Color(0x64748B), AMBER = new Color(0xF59E0B),
            RED = new Color(0xDC2626), ORANGE = new Color(0xD97706), LINE = new Color(0xE5E7EB), WHITE = Color.WHITE;

    public static Font font(int style, float size) { return new Font("Segoe UI", style, 12).deriveFont(style, size); }

    public static JLabel label(String text, int style, float size, Color c) {
        JLabel l = new JLabel(text);
        l.setFont(font(style, size));
        l.setForeground(c);
        return l;
    }

    public static Color priorityColor(Priority p) {
        switch (p) { case ESSENTIAL: return INK; case IMPORTANT: return ORANGE; default: return TEAL; }
    }

    public static Color statusColor(BillStatus s) {
        switch (s) { case OVERDUE: return RED; case DUE_SOON: return ORANGE; case PAID: return TEAL; default: return MUTED; }
    }

    public static JButton primary(String text) { return new RoundedButton(text, TEAL, WHITE); }
    public static JButton soft(String text) { return new RoundedButton(text, TEAL_LIGHT, new Color(0x0B6B63)); }

    /** Pill-shaped button. */
    public static class RoundedButton extends JButton {
        private final Color bg;
        public RoundedButton(String text, Color bg, Color fg) {
            super(text);
            this.bg = bg;
            setForeground(fg);
            setFont(font(Font.BOLD, 14));
            setContentAreaFilled(false); setBorderPainted(false); setFocusPainted(false); setOpaque(false);
            setBorder(new EmptyBorder(10, 20, 10, 20));
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        }
        @Override protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(!isEnabled() ? new Color(0xE5E7EB) : getModel().isRollover() ? bg.darker() : bg);
            g2.fillRoundRect(0, 0, getWidth(), getHeight(), 18, 18);
            g2.dispose();
            super.paintComponent(g);
        }
    }
}
