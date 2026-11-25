package bayadbuddy.ui;

import bayadbuddy.model.*;
import bayadbuddy.service.FinanceService;
import bayadbuddy.util.Fmt;

import javax.swing.*;
import java.awt.*;
import java.math.BigDecimal;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/** Dashboard: safe-to-spend, cycle summary, 50/30/20 guide, bills needing attention, ledger. */
public class OverviewPage extends BasePage {
    private final Runnable openBills;

    public OverviewPage(FinanceService svc, Runnable openBills) {
        super(svc, "Magandang araw · Payday Cycle", "Welcome back, " + svc.getNickname());
        this.openBills = openBills;
        refresh();
    }

    @Override public void refresh() {
        body.removeAll();
        body.setLayout(new BoxLayout(body, BoxLayout.Y_AXIS));
        body.add(topRow());       body.add(gap(18));
        body.add(guideCard());    body.add(gap(18));
        body.add(attentionSection()); body.add(gap(18));
        body.add(ledgerCard());
        body.revalidate(); body.repaint();
    }

    private static JPanel col(JPanel p) { p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS)); return p; }
    private static <T extends JComponent> T left(T c) { c.setAlignmentX(Component.LEFT_ALIGNMENT); return c; }

    private JPanel topRow() {
        JPanel row = new JPanel(new GridBagLayout()); row.setOpaque(false);
        GridBagConstraints g = new GridBagConstraints();
        g.fill = GridBagConstraints.BOTH; g.weighty = 1;
        g.gridx = 0; g.weightx = 1.4; g.insets = new Insets(0, 0, 0, 18); row.add(safeCard(), g);
        g.gridx = 1; g.weightx = 1; g.insets = new Insets(0, 0, 0, 0); row.add(summaryCard(), g);
        return row;
    }

    private JPanel safeCard() {
        RoundedPanel c = new RoundedPanel(new BorderLayout(), 24);
        JPanel in = col(new JPanel()); in.setOpaque(false);
        in.add(left(Theme.label("Daily Safe-Spend Allowance", Font.PLAIN, 13, Theme.MUTED)));
        in.add(gap(8));
        JPanel big = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0)); big.setOpaque(false);
        big.add(Theme.label(Fmt.peso(svc.safeToSpendPerDay()), Font.BOLD, 44, Theme.INK));
        big.add(Box.createHorizontalStrut(10)); big.add(Theme.label("per day worry-free", Font.BOLD, 13, Theme.TEAL));
        in.add(left(big));
        in.add(gap(8));
        JLabel sentence = new JLabel("<html><div style='width:420px'>You have <b>" + Fmt.peso(svc.safeToSpendTotal())
                + "</b> available for everyday expenses over the next " + svc.getDaysLeft()
                + " days, with all upcoming bills and your 20% savings goal already protected.</div></html>");
        sentence.setFont(Theme.font(Font.PLAIN, 14)); sentence.setForeground(Theme.MUTED);
        in.add(left(sentence));
        in.add(gap(8));
        in.add(left(Theme.label("Safe-Spend = (Available − Unpaid Bills − Savings) ÷ Days", Font.PLAIN, 11, Theme.MUTED)));
        in.add(gap(16));
        JPanel btns = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0)); btns.setOpaque(false);
        JButton log = Theme.primary("Log Today's Spend"); log.addActionListener(e -> LogEntryDialog.show(this, svc));
        JButton adj = Theme.soft("Adjust Payday Plan"); adj.addActionListener(e -> adjustPayday());
        btns.add(log); btns.add(Box.createHorizontalStrut(10)); btns.add(adj);
        in.add(left(btns));
        c.add(in);
        return c;
    }

    private void adjustPayday() {
        JTextField net = new JTextField(svc.getMonthlyNet().toPlainString()), days = new JTextField(String.valueOf(svc.getDaysLeft()));
        JPanel p = new JPanel(new GridLayout(0, 2, 8, 8));
        p.add(new JLabel("Monthly net sweldo (₱)")); p.add(net);
        p.add(new JLabel("Days remaining in cycle")); p.add(days);
        if (JOptionPane.showConfirmDialog(this, p, "Adjust Payday Plan", JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE) != JOptionPane.OK_OPTION) return;
        try { svc.updatePayday(new BigDecimal(net.getText().trim()), Integer.parseInt(days.getText().trim())); }
        catch (IllegalArgumentException e) { JOptionPane.showMessageDialog(this, "Enter a valid income and days (1–31).", "Invalid input", JOptionPane.WARNING_MESSAGE); }
    }

    private JPanel summaryCard() {
        RoundedPanel c = new RoundedPanel(new GridLayout(0, 1, 0, 10), 24);
        long settled = svc.getBills().stream().filter(Bill::isPaid).count();
        c.add(statRow("Total Cycle Income", Fmt.pesoWhole(svc.cycleIncome()), "+" + Fmt.pesoWhole(svc.getSideIncome()) + " side", Theme.TEAL));
        c.add(statRow("Unpaid Bills Remaining", Fmt.peso(svc.unpaidBillsTotal()), settled + "/" + svc.getBills().size() + " settled →", Theme.TEAL));
        JPanel r = statRow("Total Savings Jars", Fmt.pesoWhole(svc.goalsSaved()), "of " + Fmt.pesoWhole(svc.goalsTarget()) + " goal", Theme.ORANGE);
        c.add(r);
        return c;
    }

    private JPanel statRow(String label, String value, String side, Color sideColor) {
        JPanel p = new JPanel(new BorderLayout()); p.setOpaque(false);
        JPanel l = col(new JPanel()); l.setOpaque(false);
        l.add(Theme.label(label, Font.PLAIN, 12, Theme.MUTED));
        l.add(Theme.label(value, Font.BOLD, 24, Theme.INK));
        p.add(l, BorderLayout.WEST);
        p.add(Theme.label(side, Font.BOLD, 12, sideColor), BorderLayout.EAST);
        return p;
    }

    private JPanel guideCard() {
        RoundedPanel c = new RoundedPanel(new BorderLayout(0, 12), 24);
        JPanel head = col(new JPanel()); head.setOpaque(false);
        head.add(left(Theme.label("50/30/20 Payday Guide", Font.BOLD, 18, Theme.INK)));
        head.add(left(Theme.label("Balanced allocation across essential bills, flexible living, and future goals", Font.PLAIN, 12, Theme.MUTED)));
        head.add(gap(10));
        head.add(left(new Meter(new double[]{50, 30, 20}, new Color[]{Theme.INK, Theme.TEAL, Theme.AMBER})));
        c.add(head, BorderLayout.NORTH);
        JPanel cols = new JPanel(new GridLayout(1, 3, 12, 0)); cols.setOpaque(false);
        cols.add(guideCol("Essential (50%)", svc.guide(50), Theme.INK));
        cols.add(guideCol("Flexible (30%)", svc.guide(30), Theme.TEAL));
        cols.add(guideCol("Important (20%)", svc.guide(20), new Color(0x92610A)));
        c.add(cols, BorderLayout.CENTER);
        return c;
    }

    private JPanel guideCol(String t, BigDecimal v, Color col) {
        JPanel p = col(new JPanel()); p.setOpaque(false);
        p.add(Theme.label(t, Font.BOLD, 13, col));
        p.add(Theme.label(Fmt.pesoWhole(v), Font.BOLD, 22, Theme.INK));
        return p;
    }

    private JPanel attentionSection() {
        JPanel sec = new JPanel(new BorderLayout(0, 10)); sec.setOpaque(false);
        JPanel head = new JPanel(new BorderLayout()); head.setOpaque(false);
        JPanel t = col(new JPanel()); t.setOpaque(false);
        t.add(left(Theme.label("Bills Needing Attention", Font.BOLD, 20, Theme.INK)));
        t.add(left(Theme.label("Tap Mark as Paid to settle a bill and update your safe-spend immediately", Font.PLAIN, 12, Theme.MUTED)));
        head.add(t, BorderLayout.WEST);
        JButton all = new JButton("All " + svc.getBills().size() + " bills  →");
        all.setBorderPainted(false); all.setContentAreaFilled(false); all.setForeground(new Color(0x0B6B63));
        all.setFont(Theme.font(Font.BOLD, 13)); all.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        all.addActionListener(e -> openBills.run());
        head.add(all, BorderLayout.EAST);
        sec.add(head, BorderLayout.NORTH);

        List<Bill> unpaid = new ArrayList<>();
        for (Bill b : svc.getBills()) if (!b.isPaid()) unpaid.add(b);
        unpaid.sort(Comparator.comparing(Bill::getDueDate));
        JPanel grid = new JPanel(new GridLayout(1, 3, 16, 0)); grid.setOpaque(false);
        for (int i = 0; i < 3; i++) {
            if (i < unpaid.size()) grid.add(new BillCard(unpaid.get(i), svc));
            else { JPanel empty = new JPanel(); empty.setOpaque(false); grid.add(empty); }
        }
        sec.add(grid, BorderLayout.CENTER);
        return sec;
    }

    private JPanel ledgerCard() {
        RoundedPanel c = new RoundedPanel(new BorderLayout(0, 8), 22);
        JPanel h = col(new JPanel()); h.setOpaque(false);
        h.add(left(Theme.label("Recent Ledger", Font.BOLD, 18, Theme.INK)));
        h.add(left(Theme.label("Explicit peso decimals preserved for transaction accuracy", Font.PLAIN, 12, Theme.MUTED)));
        c.add(h, BorderLayout.NORTH);
        JPanel rows = new JPanel(new GridLayout(0, 1, 0, 0)); rows.setOpaque(false);
        int shown = 0;
        for (Transaction t : svc.getLedger()) {
            if (shown++ == 6) break;
            JPanel r = new JPanel(new BorderLayout()); r.setOpaque(false);
            r.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, Theme.LINE), BorderFactory.createEmptyBorder(10, 0, 10, 0)));
            JPanel l = col(new JPanel()); l.setOpaque(false);
            l.add(Theme.label(t.getDescription(), Font.BOLD, 14, Theme.INK));
            l.add(Theme.label(t.getCategory() + " · " + t.getPriority().label() + " · " + t.getDate().format(DateTimeFormatter.ofPattern("MMM d")), Font.PLAIN, 12, Theme.MUTED));
            boolean inc = t instanceof Income;
            r.add(l, BorderLayout.WEST);
            r.add(Theme.label((inc ? "+" : "-") + Fmt.peso(t.getAmount()), Font.BOLD, 15, inc ? Theme.TEAL : Theme.INK), BorderLayout.EAST);
            rows.add(r);
        }
        c.add(rows, BorderLayout.CENTER);
        return c;
    }
}
