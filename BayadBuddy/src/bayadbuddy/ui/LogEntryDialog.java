package bayadbuddy.ui;

import bayadbuddy.model.*;
import bayadbuddy.service.FinanceService;

import javax.swing.*;
import java.awt.*;
import java.math.BigDecimal;

/** "Log Entry": record income or an expense with validation. */
public final class LogEntryDialog {
    private LogEntryDialog() {}

    public static void show(Component parent, FinanceService svc) {
        JComboBox<String> type = new JComboBox<>(new String[]{"Expense", "Income"});
        JTextField desc = new JTextField(18), amt = new JTextField(10), cat = new JTextField("General");
        JComboBox<Priority> pr = new JComboBox<>(Priority.values());
        JPanel p = new JPanel(new GridLayout(0, 2, 8, 8));
        p.add(new JLabel("Type")); p.add(type);
        p.add(new JLabel("Description")); p.add(desc);
        p.add(new JLabel("Amount (₱)")); p.add(amt);
        p.add(new JLabel("Category")); p.add(cat);
        p.add(new JLabel("Priority")); p.add(pr);
        if (JOptionPane.showConfirmDialog(parent, p, "Log Entry", JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE) != JOptionPane.OK_OPTION) return;
        try {
            BigDecimal a = new BigDecimal(amt.getText().trim().replace(",", ""));
            Priority priority = (Priority) pr.getSelectedItem();
            Transaction t = "Income".equals(type.getSelectedItem())
                    ? new Income(desc.getText(), cat.getText(), a, svc.today(), priority)
                    : new Expense(desc.getText(), cat.getText(), a, svc.today(), priority);
            svc.record(t);
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(parent, "Please enter a valid amount.", "Invalid input", JOptionPane.WARNING_MESSAGE);
        } catch (IllegalArgumentException | IllegalStateException e) {
            JOptionPane.showMessageDialog(parent, e.getMessage(), "Cannot save entry", JOptionPane.WARNING_MESSAGE);
        }
    }
}
