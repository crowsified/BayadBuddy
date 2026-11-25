package bayadbuddy.ui;

import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

/** The floating robot icon (drawn with Graphics2D, no image files needed). */
public class BotButton extends JComponent {
    private boolean hover;

    public BotButton(Runnable onClick) {
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        setToolTipText("Ask BayadBuddy AI · budgeting tips");
        addMouseListener(new MouseAdapter() {
            @Override public void mouseClicked(MouseEvent e) { onClick.run(); }
            @Override public void mouseEntered(MouseEvent e) { hover = true; repaint(); }
            @Override public void mouseExited(MouseEvent e) { hover = false; repaint(); }
        });
    }
    @Override public Dimension getPreferredSize() { return new Dimension(64, 64); }

    @Override protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setColor(new Color(0, 0, 0, 40)); g2.fillOval(4, 6, 56, 56);                    // shadow
        g2.setColor(hover ? Theme.TEAL.darker() : Theme.TEAL); g2.fillOval(2, 2, 56, 56);   // body
        g2.setColor(Color.WHITE);
        g2.fillRoundRect(16, 20, 28, 22, 10, 10);                                           // head
        g2.fillRect(29, 12, 2, 8); g2.fillOval(27, 8, 6, 6);                                // antenna
        g2.fillRoundRect(12, 27, 4, 8, 3, 3); g2.fillRoundRect(44, 27, 4, 8, 3, 3);        // ears
        g2.setColor(Theme.TEAL); g2.fillOval(22, 26, 5, 5); g2.fillOval(33, 26, 5, 5);      // eyes
        g2.setStroke(new BasicStroke(2f)); g2.drawArc(24, 31, 12, 6, 200, 140);             // smile
        g2.dispose();
    }
}
