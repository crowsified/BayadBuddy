package bayadbuddy.ui;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

/** White rounded "card" container used across all pages. */
public class RoundedPanel extends JPanel {
    private final int radius;
    private final Color fill;

    public RoundedPanel(LayoutManager lm, int pad) { this(lm, pad, Theme.WHITE, 24); }
    public RoundedPanel(LayoutManager lm, int pad, Color fill, int radius) {
        super(lm);
        this.radius = radius; this.fill = fill;
        setOpaque(false);
        setBorder(new EmptyBorder(pad, pad, pad, pad));
    }
    @Override protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setColor(fill);
        g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, radius, radius);
        if (fill == Theme.WHITE) { g2.setColor(new Color(0xE8EEF0)); g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, radius, radius); }
        g2.dispose();
        super.paintComponent(g);
    }
}
