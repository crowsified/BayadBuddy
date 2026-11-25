package bayadbuddy.ui;

import bayadbuddy.service.FinanceService;

import javax.swing.*;
import java.awt.*;
import java.util.List;

/** Prepared page: shows a live data preview and a TODO checklist for the team. */
public abstract class PlannedPage extends BasePage {
    private final List<String> todos;

    protected PlannedPage(FinanceService svc, String eyebrow, String title, List<String> todos) {
        super(svc, eyebrow, title);
        this.todos = todos;
    }

    /** Subclasses return a data preview (or null). */
    protected abstract JComponent preview();

    @Override public void refresh() {
        body.removeAll();
        body.setLayout(new BoxLayout(body, BoxLayout.Y_AXIS));
        JComponent pv = preview();
        if (pv != null) { body.add(pv); body.add(gap(18)); }
        RoundedPanel todo = new RoundedPanel(new BorderLayout(), 22, new Color(0xFFF7E0), 22);
        JPanel col = new JPanel(); col.setOpaque(false); col.setLayout(new BoxLayout(col, BoxLayout.Y_AXIS));
        col.add(Theme.label("🚧  Prepared page — TODO for the team", Font.BOLD, 15, new Color(0x92610A)));
        col.add(gap(8));
        for (String t : todos) col.add(Theme.label("☐  " + t, Font.PLAIN, 13, Theme.INK));
        todo.add(col);
        body.add(todo);
        body.revalidate(); body.repaint();
    }

    protected JPanel row(String left, String right, double value, Color color) {
        JPanel p = new JPanel(); p.setOpaque(false); p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
        JPanel line = new JPanel(new BorderLayout()); line.setOpaque(false);
        line.add(Theme.label(left, Font.BOLD, 14, Theme.INK), BorderLayout.WEST);
        line.add(Theme.label(right, Font.PLAIN, 12, Theme.MUTED), BorderLayout.EAST);
        p.add(line); p.add(gap(6)); p.add(new Meter(value, color)); p.add(gap(14));
        return p;
    }
}
