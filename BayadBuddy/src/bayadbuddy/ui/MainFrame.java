package bayadbuddy.ui;

import bayadbuddy.service.*;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.util.LinkedHashMap;
import java.util.Map;

/** Top navigation, CardLayout page switching, and the floating AI robot overlay. */
public class MainFrame extends JFrame {
    private final CardLayout cards = new CardLayout();
    private final JPanel stage = new JPanel(cards);
    private final Map<String, BasePage> pages = new LinkedHashMap<>();
    private final Map<String, JButton> navButtons = new LinkedHashMap<>();
    private ChatDialog chat;

    public MainFrame(FinanceService svc) {
        super("BayadBuddy — Pay · Plan · Progress");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(1200, 820);
        setMinimumSize(new Dimension(980, 640));
        setLocationRelativeTo(null);

        pages.put("Overview", new OverviewPage(svc, () -> show("Bills")));
        pages.put("Bills", new BillsPage(svc));
        pages.put("Budget", new BudgetPage(svc));
        pages.put("Goals", new GoalsPage(svc));
        pages.forEach((name, page) -> {
            JScrollPane sp = new JScrollPane(page); sp.setBorder(null); sp.getViewport().setBackground(Theme.BG);
            sp.getVerticalScrollBar().setUnitIncrement(18);
            stage.add(sp, name);
        });
        svc.onChange(() -> pages.values().forEach(Refreshable::refresh));   // Observer: any change refreshes every page

        JPanel nav = new JPanel(new BorderLayout()); nav.setBackground(new Color(0xF4FFF9)); nav.setBorder(new EmptyBorder(14, 70, 14, 70));
        nav.add(Theme.label("BayadBuddy", Font.BOLD, 22, Theme.INK), BorderLayout.WEST);
        JPanel links = new JPanel(new FlowLayout(FlowLayout.CENTER, 22, 0)); links.setOpaque(false);
        for (String name : pages.keySet()) {
            JButton b = new JButton(name);
            b.setBorderPainted(false); b.setContentAreaFilled(false); b.setFocusPainted(false);
            b.setFont(Theme.font(Font.BOLD, 14)); b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            b.addActionListener(e -> show(name));
            navButtons.put(name, b); links.add(b);
        }
        nav.add(links, BorderLayout.CENTER);
        JButton log = Theme.primary("+  Log Entry"); log.addActionListener(e -> LogEntryDialog.show(this, svc));
        nav.add(log, BorderLayout.EAST);

        JPanel base = new JPanel(new BorderLayout()); base.add(nav, BorderLayout.NORTH); base.add(stage, BorderLayout.CENTER);

        ChatAdvisor advisor = new RuleBasedAdvisor(svc);
        BotButton bot = new BotButton(() -> toggleChat(advisor));
        JLayeredPane root = new JLayeredPane() {
            @Override public void doLayout() {
                base.setBounds(0, 0, getWidth(), getHeight());
                bot.setBounds((getWidth() - 64) / 2, getHeight() - 92, 64, 64);
            }
        };
        root.add(base, JLayeredPane.DEFAULT_LAYER);
        root.add(bot, JLayeredPane.PALETTE_LAYER);
        setContentPane(root);
        show("Overview");
    }

    private void show(String name) {
        pages.get(name).refresh();
        cards.show(stage, name);
        navButtons.forEach((n, b) -> b.setForeground(n.equals(name) ? Theme.TEAL : Theme.INK));
    }

    private void toggleChat(ChatAdvisor advisor) {
        if (chat == null) {
            chat = new ChatDialog(this, advisor);
            chat.setLocation(getX() + (getWidth() - chat.getWidth()) / 2, getY() + getHeight() - chat.getHeight() - 110);
        }
        chat.setVisible(!chat.isVisible());
    }
}
