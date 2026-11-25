package bayadbuddy.ui;

import bayadbuddy.service.FinanceService;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

/** ABSTRACT page: shared header + scrolling behaviour. Subclasses fill `body` in refresh(). */
public abstract class BasePage extends JPanel implements Scrollable, Refreshable {
    protected final FinanceService svc;
    protected final JPanel body = new JPanel();
    private final JPanel header = new JPanel(new BorderLayout());

    protected BasePage(FinanceService svc, String eyebrow, String title) {
        this.svc = svc;
        setLayout(new BorderLayout(0, 18));
        setBackground(Theme.BG);
        setBorder(new EmptyBorder(24, 70, 100, 70));
        header.setOpaque(false);
        JPanel titles = new JPanel(); titles.setOpaque(false); titles.setLayout(new BoxLayout(titles, BoxLayout.Y_AXIS));
        titles.add(Theme.label(eyebrow, Font.BOLD, 12, Theme.TEAL));
        titles.add(Theme.label(title, Font.BOLD, 32, Theme.INK));
        header.add(titles, BorderLayout.WEST);
        body.setOpaque(false);
        add(header, BorderLayout.NORTH);
        add(body, BorderLayout.CENTER);
    }

    protected void setHeaderAction(JComponent c) { header.add(c, BorderLayout.EAST); }

    /** Helper: vertical gap inside BoxLayout bodies. */
    protected static Component gap(int h) { return Box.createVerticalStrut(h); }

    // --- Scrollable: track viewport width so layouts stretch, scroll vertically ---
    @Override public Dimension getPreferredScrollableViewportSize() { return getPreferredSize(); }
    @Override public int getScrollableUnitIncrement(Rectangle r, int o, int d) { return 18; }
    @Override public int getScrollableBlockIncrement(Rectangle r, int o, int d) { return 140; }
    @Override public boolean getScrollableTracksViewportWidth() { return true; }
    @Override public boolean getScrollableTracksViewportHeight() { return false; }
}
