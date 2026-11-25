package bayadbuddy.ui;

import bayadbuddy.service.ChatAdvisor;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

/** Chat window + "suggestion box" of tappable budgeting questions. */
public class ChatDialog extends JDialog {
    private final ChatAdvisor advisor;
    private final JPanel messages = new JPanel();
    private final JScrollPane scroll;
    private final JTextField input = new JTextField();

    public ChatDialog(Frame owner, ChatAdvisor advisor) {
        super(owner, "BayadBuddy AI Assistant", false);
        this.advisor = advisor;
        setSize(390, 560);
        getContentPane().setBackground(Theme.BG);
        setLayout(new BorderLayout(0, 8));

        JPanel head = new JPanel(new BorderLayout()); head.setBackground(Theme.TEAL); head.setBorder(new EmptyBorder(12, 16, 12, 16));
        head.add(Theme.label("BayadBuddy AI", Font.BOLD, 16, Color.WHITE), BorderLayout.NORTH);
        head.add(Theme.label("Your budgeting helper · tap a suggestion below", Font.PLAIN, 12, new Color(0xD5F5EF)), BorderLayout.SOUTH);
        add(head, BorderLayout.NORTH);

        messages.setLayout(new BoxLayout(messages, BoxLayout.Y_AXIS));
        messages.setBackground(Theme.BG); messages.setBorder(new EmptyBorder(8, 10, 8, 10));
        scroll = new JScrollPane(messages); scroll.setBorder(null);
        scroll.getVerticalScrollBar().setUnitIncrement(16);
        add(scroll, BorderLayout.CENTER);

        JPanel south = new JPanel(new BorderLayout(0, 8)); south.setOpaque(false); south.setBorder(new EmptyBorder(0, 10, 10, 10));
        JPanel box = new JPanel(new GridLayout(0, 1, 0, 5)); box.setOpaque(false);
        box.add(Theme.label("💡 Suggestion box", Font.BOLD, 12, Theme.MUTED));
        for (String s : advisor.suggestions()) {
            JButton chip = Theme.soft(s); chip.setFont(Theme.font(Font.PLAIN, 12));
            chip.setHorizontalAlignment(SwingConstants.LEFT);
            chip.addActionListener(e -> ask(s));
            box.add(chip);
        }
        JPanel inputRow = new JPanel(new BorderLayout(6, 0)); inputRow.setOpaque(false);
        JButton send = Theme.primary("Send");
        inputRow.add(input, BorderLayout.CENTER); inputRow.add(send, BorderLayout.EAST);
        send.addActionListener(e -> submit()); input.addActionListener(e -> submit());
        south.add(box, BorderLayout.CENTER); south.add(inputRow, BorderLayout.SOUTH);
        add(south, BorderLayout.SOUTH);

        bubble("Kumusta! I'm your BayadBuddy assistant. Ask me anything about budgeting, or tap a suggestion below. "
                + "(I'm an offline helper — I only use the data on your device.)", true);
    }

    private void submit() { String t = input.getText().trim(); if (!t.isEmpty()) { input.setText(""); ask(t); } }

    private void ask(String q) {
        bubble(q, false);
        Timer t = new Timer(350, e -> bubble(advisor.reply(q), true));   // small "thinking" delay
        t.setRepeats(false); t.start();
    }

    private void bubble(String text, boolean bot) {
        String html = text.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;").replace("\n", "<br>");
        JLabel l = new JLabel("<html><div style='width:250px'>" + html + "</div></html>");
        l.setFont(Theme.font(Font.PLAIN, 13)); l.setForeground(bot ? Theme.INK : Color.WHITE);
        RoundedPanel b = new RoundedPanel(new BorderLayout(), 10, bot ? Theme.WHITE : Theme.TEAL, 16); b.add(l);
        JPanel row = new JPanel(new FlowLayout(bot ? FlowLayout.LEFT : FlowLayout.RIGHT, 0, 4)); row.setOpaque(false); row.add(b);
        row.setMaximumSize(new Dimension(Integer.MAX_VALUE, row.getPreferredSize().height + 8));
        messages.add(row); messages.revalidate();
        SwingUtilities.invokeLater(() -> scroll.getVerticalScrollBar().setValue(scroll.getVerticalScrollBar().getMaximum()));
    }
}
