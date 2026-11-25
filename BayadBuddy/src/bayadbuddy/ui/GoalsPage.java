package bayadbuddy.ui;

import bayadbuddy.model.SavingsGoal;
import bayadbuddy.service.FinanceService;
import bayadbuddy.util.Fmt;

import javax.swing.*;
import java.awt.*;
import java.util.List;

public class GoalsPage extends PlannedPage {
    public GoalsPage(FinanceService svc) {
        super(svc, "Milestone Jars & Streaks", "Savings Goals", List.of(
                "'New Savings Jar' dialog (name, target, deadline) → svc.getGoals().add(...)",
                "Contribute button per jar → SavingsGoal.contribute()",
                "Combined milestone progress card with gradient bar",
                "Goal cards in a grid with image support + weekly streak counter",
                "Show 'monthly savings needed' using SavingsGoal.monthlyNeeded()"));
        refresh();
    }

    @Override protected JComponent preview() {
        RoundedPanel c = new RoundedPanel(new BorderLayout(), 22);
        JPanel col = new JPanel(); col.setOpaque(false); col.setLayout(new BoxLayout(col, BoxLayout.Y_AXIS));
        col.add(Theme.label(Fmt.pesoWhole(svc.goalsSaved()) + "  of " + Fmt.pesoWhole(svc.goalsTarget()) + " saved", Font.BOLD, 22, Theme.INK));
        col.add(gap(12));
        for (SavingsGoal g : svc.getGoals())
            col.add(row(g.getName() + "  ·  🔥 " + g.getStreakWeeks() + "-week streak",
                    Fmt.pesoWhole(g.getSaved()) + " / " + Fmt.pesoWhole(g.getTarget()) + " · save " + Fmt.peso(g.monthlyNeeded(svc.today())) + "/mo",
                    g.progress(), Theme.AMBER));
        c.add(col);
        return c;
    }
}
