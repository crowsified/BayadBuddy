package bayadbuddy.ui;

import bayadbuddy.model.Envelope;
import bayadbuddy.service.FinanceService;
import bayadbuddy.util.Fmt;

import javax.swing.*;
import java.awt.*;
import java.util.List;

public class BudgetPage extends PlannedPage {
    public BudgetPage(FinanceService svc) {
        super(svc, "50 / 30 / 20 Payday Allocator & Envelopes", "Calm Monthly Budget", List.of(
                "Base Payday Income form (monthly net + days remaining) → call svc.updatePayday()",
                "Split ratio presets: 50/30/20, 60/20/20, 45/25/30 with sliders",
                "Envelope cards with 'Adjust Cap' (Envelope.setCap) and 'Log Spend' (Envelope.spend)",
                "Link Log Entry categories to envelopes so spending updates automatically",
                "Warn when an envelope passes 90% usage"));
        refresh();
    }

    @Override protected JComponent preview() {
        RoundedPanel c = new RoundedPanel(new BorderLayout(), 22);
        JPanel col = new JPanel(); col.setOpaque(false); col.setLayout(new BoxLayout(col, BoxLayout.Y_AXIS));
        col.add(Theme.label("Spending Envelopes (live preview)", Font.BOLD, 18, Theme.INK)); col.add(gap(12));
        for (Envelope e : svc.getEnvelopes())
            col.add(row(e.getName() + "  ·  " + e.getPriority().label(),
                    Fmt.peso(e.getSpent()) + " of " + Fmt.peso(e.getCap()) + "  (" + Fmt.peso(e.remaining()) + " left)",
                    e.usage(), Theme.priorityColor(e.getPriority()) == Theme.INK ? Theme.TEAL : Theme.priorityColor(e.getPriority())));
        c.add(col);
        return c;
    }
}
