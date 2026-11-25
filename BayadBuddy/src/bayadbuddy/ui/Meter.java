package bayadbuddy.ui;

import javax.swing.*;
import java.awt.*;

/** Thin rounded progress bar (value 0..1), optionally segmented. */
public class Meter extends JComponent {
    private final double[] weights; private final Color[] colors; private final double value; private final Color single;

    public Meter(double value, Color color) { this.value = Math.min(1, Math.max(0, value)); this.single = color; this.weights = null; this.colors = null; }
    public Meter(double[] weights, Color[] colors) { this.weights = weights; this.colors = colors; this.value = 0; this.single = null; }

    @Override public Dimension getPreferredSize() { return new Dimension(100, 10); }
    @Override public Dimension getMaximumSize() { return new Dimension(Integer.MAX_VALUE, 10); }

    @Override protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        int w = getWidth(), h = getHeight();
        Shape clip = new java.awt.geom.RoundRectangle2D.Float(0, 0, w, h, h, h);
        g2.setClip(clip);
        g2.setColor(new Color(0xF1F5F9)); g2.fillRect(0, 0, w, h);
        if (weights == null) { g2.setColor(single); g2.fillRect(0, 0, (int) (w * value), h); }
        else {
            double total = 0; for (double x : weights) total += x;
            int x = 0;
            for (int i = 0; i < weights.length; i++) {
                int sw = (int) Math.round(w * weights[i] / total);
                g2.setColor(colors[i]); g2.fillRect(x, 0, sw - 2, h); x += sw;
            }
        }
        g2.dispose();
    }
}
