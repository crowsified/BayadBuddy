package bayadbuddy.service;

import bayadbuddy.model.*;
import bayadbuddy.util.Fmt;

import java.util.ArrayList;
import java.util.List;

/** Offline assistant: keyword intent matching over the user's real data. */
public class RuleBasedAdvisor implements ChatAdvisor {
    private final FinanceService svc;
    public RuleBasedAdvisor(FinanceService svc) { this.svc = svc; }

    @Override public List<String> suggestions() {
        List<String> s = new ArrayList<>();
        s.add("How can I make budgeting easy?");
        s.add("What's my safe-to-spend today?");
        s.add("Which bill should I pay first?");
        s.add("Give me a saving tip");
        if (svc.getBills().stream().anyMatch(b -> b.status(svc.today()) == BillStatus.OVERDUE))
            s.add("I have an overdue bill. Help!");
        return s;
    }

    @Override public String reply(String q) {
        String t = q.toLowerCase();
        if (has(t, "overdue", "late", "help")) return overdueAdvice();
        if (has(t, "safe", "spend", "allowance", "daily"))
            return "Your safe-to-spend is " + Fmt.peso(svc.safeToSpendPerDay()) + " per day for the next " + svc.getDaysLeft()
                    + " days.\nFormula: (Available " + Fmt.peso(svc.availableMoney()) + " − Unpaid bills " + Fmt.peso(svc.unpaidBillsTotal())
                    + " − Savings " + Fmt.peso(svc.savingsAllocation()) + ") ÷ " + svc.getDaysLeft() + " days.";
        if (has(t, "first", "priority", "which bill", "pay"))
            return "Pay in this order: Essential (rent, electricity, water, work transport) → Important (government contributions) → Flexible (subscriptions).\n"
                    + "Tap 'Budget Rescue' in the Bills page to see a plan using your current money.";
        if (has(t, "saving", "save", "ipon"))
            return "Try 'pay yourself first': move 20% on payday (" + Fmt.peso(svc.savingsAllocation()) + " this cycle) before spending anything.\n"
                    + "Small, regular transfers beat big, occasional ones — keep your streak going!";
        if (has(t, "easy", "tip", "budget", "start", "how"))
            return tips();
        return "I can help with budgeting tips, your safe-to-spend, bill priorities, and savings. Try one of the suggestions below!";
    }

    private String tips() {
        return "5 steps to make budgeting easy:\n"
                + "1. Follow the 50/30/20 guide: 50% needs, 30% wants, 20% savings.\n"
                + "2. Log every spend the same day — it takes 10 seconds.\n"
                + "3. Pay Essential bills first, then Important, then Flexible.\n"
                + "4. Use envelopes: when a category cap is empty, pause that spending.\n"
                + "5. Do a 5-minute weekly check-in on your Overview page.";
    }

    private String overdueAdvice() {
        List<String> names = new ArrayList<>();
        for (Bill b : svc.getBills()) if (b.status(svc.today()) == BillStatus.OVERDUE) names.add(b.getName());
        if (names.isEmpty()) return "Good news: you have no overdue bills right now!";
        return "Overdue: " + String.join(", ", names) + ".\nPay Essential ones first, contact the biller if you can't pay in full, "
                + "and consider cancelling Flexible subscriptions you don't use.";
    }

    private static boolean has(String t, String... keys) { for (String k : keys) if (t.contains(k)) return true; return false; }
}
