package bayadbuddy.ui;

import bayadbuddy.model.*;
import bayadbuddy.service.FinanceService;
import bayadbuddy.util.Fmt;

import javax.swing.*;
import java.awt.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/** Monthly Bills Checklist: summary, filters, search, add bill, mark paid, Budget Rescue. */
public class BillsPage extends BasePage {
    private static final String[] FILTERS = {"All Bills", "Due Soon", "Overdue", "Upcoming", "Paid"};
    private String filter = FILTERS[0];
    private final JPanel summary = new JPanel(new GridLayout(1, 4, 0, 0));
    private final JPanel grid = new JPanel(new GridLayout(0, 3, 16, 16));
    private final JTextField search = new JTextField();
    private final List<JToggleButton> chips = new ArrayList<>();

    public BillsPage(FinanceService svc) {
        super(svc, "Utilities & Recurring Deadlines", "Monthly Bills Checklist");

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0)); actions.setOpaque(false);
        JButton rescue = Theme.soft("Budget Rescue"); rescue.addActionListener(e -> showRescue());
        JButton add = Theme.primary("+  Add New Bill"); add.addActionListener(e -> addBill());
        actions.add(rescue); actions.add(add);
        setHeaderAction(actions);

        body.setLayout(new BorderLayout(0, 16));
        summary.setOpaque(false);
        RoundedPanel sumCard = new RoundedPanel(new BorderLayout(), 20); sumCard.add(summary);

        JPanel bar = new JPanel(new BorderLayout(16, 0)); bar.setOpaque(false);
        JPanel chipRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0)); chipRow.setOpaque(false);
        ButtonGroup bg = new ButtonGroup();
        for (String f : FILTERS) {
            JToggleButton b = new JToggleButton(f) {
                @Override protected void paintComponent(Graphics g) {
                    Graphics2D g2 = (Graphics2D) g.create();
                    g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                    g2.setColor(isSelected() ? Theme.TEAL : Theme.WHITE);
                    g2.fillRoundRect(0, 0, getWidth(), getHeight(), 16, 16);
                    g2.dispose();
                    super.paintComponent(g);
                }
            };
            b.setContentAreaFilled(false); b.setOpaque(false); b.setBorderPainted(false);
            b.setFont(Theme.font(Font.BOLD, 12)); b.setFocusPainted(false); b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            b.setBorder(BorderFactory.createEmptyBorder(8, 14, 8, 14));
            b.addActionListener(e -> { filter = f; refresh(); });
            bg.add(b); chips.add(b); chipRow.add(b);
        }
        chips.get(0).setSelected(true);
        search.setPreferredSize(new Dimension(260, 38));
        search.putClientProperty("JTextField.placeholderText", "Search Meralco, PLDT...");
        search.setToolTipText("Search by bill name or provider");
        search.addCaretListener(e -> refresh());
        JPanel searchBox = new JPanel(new BorderLayout(8, 0)); searchBox.setOpaque(false);
        searchBox.add(Theme.label("🔍 Search", Font.BOLD, 12, Theme.MUTED), BorderLayout.WEST); searchBox.add(search, BorderLayout.CENTER);
        bar.add(chipRow, BorderLayout.WEST); bar.add(searchBox, BorderLayout.EAST);

        JPanel north = new JPanel(); north.setOpaque(false); north.setLayout(new BoxLayout(north, BoxLayout.Y_AXIS));
        north.add(sumCard); north.add(gap(14)); north.add(bar);
        grid.setOpaque(false);
        JPanel gridWrap = new JPanel(new BorderLayout()); gridWrap.setOpaque(false); gridWrap.add(grid, BorderLayout.NORTH);
        body.add(north, BorderLayout.NORTH); body.add(gridWrap, BorderLayout.CENTER);
        refresh();
    }

    @Override public void refresh() {
        summary.removeAll();
        summary.add(stat("Total Monthly Bills", svc.totalBills(), Theme.INK));
        summary.add(stat("Settled So Far", svc.settledBills(), Theme.TEAL));
        summary.add(stat("Due / Overdue", svc.dueSoonTotal(), Theme.ORANGE));
        summary.add(stat("Remaining to Pay", svc.unpaidBillsTotal(), Theme.INK));

        for (JToggleButton b : chips) { // chip styling
            boolean on = b.getText().equals(filter);
            b.setForeground(on ? Theme.WHITE : Theme.INK);
        }

        grid.removeAll();
        String q = search.getText().trim().toLowerCase();
        List<Bill> shown = new ArrayList<>();
        for (Bill b : svc.getBills()) {
            BillStatus s = b.status(svc.today());
            boolean ok = filter.equals(FILTERS[0]) || (filter.equals(FILTERS[1]) && s == BillStatus.DUE_SOON)
                    || (filter.equals(FILTERS[2]) && s == BillStatus.OVERDUE) || (filter.equals(FILTERS[3]) && s == BillStatus.UPCOMING)
                    || (filter.equals(FILTERS[4]) && s == BillStatus.PAID);
            if (ok && (q.isEmpty() || b.getName().toLowerCase().contains(q) || b.getProvider().toLowerCase().contains(q))) shown.add(b);
        }
        shown.sort(Comparator.comparing(Bill::isPaid).thenComparing(Bill::getDueDate));
        for (Bill b : shown) grid.add(new BillCard(b, svc));
        // pad to keep 3 columns tidy
        for (int i = shown.size() % 3; i != 0 && i < 3; i++) { JPanel p = new JPanel(); p.setOpaque(false); grid.add(p); }
        if (shown.isEmpty()) { grid.setLayout(new GridLayout(1, 1)); grid.add(Theme.label("No bills match this view.", Font.PLAIN, 14, Theme.MUTED)); }
        else grid.setLayout(new GridLayout(0, 3, 16, 16));
        revalidate(); repaint();
    }

    private JPanel stat(String label, BigDecimal v, Color c) {
        JPanel p = new JPanel(); p.setOpaque(false); p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
        p.add(Theme.label(label, Font.PLAIN, 12, Theme.MUTED));
        p.add(Theme.label(Fmt.peso(v), Font.BOLD, 26, c));
        return p;
    }

    private void addBill() {
        JTextField name = new JTextField(), provider = new JTextField(), amt = new JTextField(), due = new JTextField(svc.today().plusDays(7).toString()), note = new JTextField();
        JComboBox<Priority> pr = new JComboBox<>(Priority.values());
        JComboBox<String> rec = new JComboBox<>(new String[]{"Monthly", "Weekly", "One-time"});
        JPanel p = new JPanel(new GridLayout(0, 2, 8, 8));
        p.add(new JLabel("Bill name")); p.add(name);
        p.add(new JLabel("Provider")); p.add(provider);
        p.add(new JLabel("Amount (₱)")); p.add(amt);
        p.add(new JLabel("Due date (yyyy-mm-dd)")); p.add(due);
        p.add(new JLabel("Priority")); p.add(pr);
        p.add(new JLabel("Repeats")); p.add(rec);
        p.add(new JLabel("Note (optional)")); p.add(note);
        if (JOptionPane.showConfirmDialog(this, p, "Add New Bill", JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE) != JOptionPane.OK_OPTION) return;
        try {
            RecurrenceRule rule = "Weekly".equals(rec.getSelectedItem()) ? RecurrenceRule.WEEKLY
                    : "One-time".equals(rec.getSelectedItem()) ? RecurrenceRule.ONE_TIME : RecurrenceRule.MONTHLY;
            svc.addBill(new Bill(name.getText(), provider.getText().isBlank() ? "Biller" : provider.getText().trim(),
                    new BigDecimal(amt.getText().trim().replace(",", "")), LocalDate.parse(due.getText().trim()),
                    (Priority) pr.getSelectedItem(), rule, note.getText().trim(), false));
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Please enter a valid amount.", "Invalid input", JOptionPane.WARNING_MESSAGE);
        } catch (DateTimeParseException e) {
            JOptionPane.showMessageDialog(this, "Use the date format yyyy-mm-dd.", "Invalid date", JOptionPane.WARNING_MESSAGE);
        } catch (IllegalArgumentException e) {
            JOptionPane.showMessageDialog(this, e.getMessage(), "Invalid input", JOptionPane.WARNING_MESSAGE);
        }
    }

    private void showRescue() {
        JTextArea area = new JTextArea(String.join("\n", svc.rescuePlan(svc.safeToSpendTotal().add(svc.unpaidBillsTotal()).min(svc.availableMoney()))));
        area.setEditable(false); area.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 12)); area.setRows(12); area.setColumns(58);
        JOptionPane.showMessageDialog(this, new JScrollPane(area),
                "Budget Rescue — pay Essential → Important → Flexible (planning aid only)", JOptionPane.PLAIN_MESSAGE);
    }
}
