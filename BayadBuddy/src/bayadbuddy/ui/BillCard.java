package bayadbuddy.ui;

import bayadbuddy.model.Bill;
import bayadbuddy.model.BillStatus;
import bayadbuddy.service.FinanceService;
import bayadbuddy.util.Fmt;

import javax.swing.*;
import java.awt.*;
import java.time.format.DateTimeFormatter;

/** Reusable bill tile (used on Overview and Bills pages). */
public class BillCard extends RoundedPanel {
    public BillCard(Bill b, FinanceService svc) {
        super(new BorderLayout(0, 8), 18, Theme.WHITE, 22);
        BillStatus st = b.status(svc.today());
        long d = b.daysUntilDue(svc.today());
        String statusText = st == BillStatus.PAID ? "Paid this cycle"
                : st == BillStatus.OVERDUE ? "Overdue by " + Math.abs(d) + " days"
                : d == 0 ? "Due today" : "Due in " + d + " days";

        JPanel top = new JPanel(new BorderLayout()); top.setOpaque(false);
        top.add(Theme.label(b.getPriority().label() + " · " + b.getProvider(), Font.BOLD, 12, Theme.priorityColor(b.getPriority())), BorderLayout.WEST);
        top.add(Theme.label(statusText, Font.BOLD, 12, Theme.statusColor(st)), BorderLayout.EAST);

        JPanel mid = new JPanel(); mid.setOpaque(false); mid.setLayout(new BoxLayout(mid, BoxLayout.Y_AXIS));
        JLabel nm = Theme.label(b.getName(), Font.BOLD, 16, Theme.INK); nm.setAlignmentX(Component.LEFT_ALIGNMENT); mid.add(nm);
        mid.add(Box.createVerticalStrut(6));
        JPanel amtRow = new JPanel(new BorderLayout()); amtRow.setOpaque(false);
        amtRow.add(Theme.label(Fmt.peso(b.getAmount()), Font.BOLD, 26, Theme.INK), BorderLayout.WEST);
        amtRow.setAlignmentX(Component.LEFT_ALIGNMENT);
        amtRow.add(Theme.label("Due " + b.getDueDate().format(DateTimeFormatter.ofPattern("MMM d")) + " · " + b.getRule().label(), Font.PLAIN, 12, Theme.MUTED), BorderLayout.EAST);
        mid.add(amtRow);
        mid.add(Box.createVerticalStrut(4));
        JLabel nt = Theme.label(b.getNote() == null ? " " : b.getNote(), Font.PLAIN, 12, Theme.MUTED); nt.setAlignmentX(Component.LEFT_ALIGNMENT); mid.add(nt);

        JButton pay = Theme.soft(b.isPaid() ? "Paid" : "✓  Mark as Paid");
        pay.setEnabled(!b.isPaid());
        pay.addActionListener(e -> {
            try { svc.payBill(b); }
            catch (RuntimeException ex) { JOptionPane.showMessageDialog(this, ex.getMessage(), "Cannot pay bill", JOptionPane.WARNING_MESSAGE); }
        });

        add(top, BorderLayout.NORTH); add(mid, BorderLayout.CENTER); add(pay, BorderLayout.SOUTH);
    }
}
