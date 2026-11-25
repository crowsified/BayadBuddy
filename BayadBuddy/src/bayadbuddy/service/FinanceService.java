package bayadbuddy.service;

import bayadbuddy.model.*;
import bayadbuddy.util.Fmt;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.*;

/** Business rules + calculations. UI pages observe it through onChange(). */
public class FinanceService {
    private final LocalDate today = LocalDate.now();
    private String nickname = "Camille";
    private BigDecimal monthlyNet = new BigDecimal("48000");
    private final BigDecimal sideIncome = new BigDecimal("6500");
    private int daysLeft = 14;
    private static final BigDecimal SAVINGS_RATE = new BigDecimal("0.20");

    private final List<Account> accounts = new ArrayList<>();
    private final Repository<Bill> bills = new InMemoryRepository<>();
    private final Repository<Transaction> ledger = new InMemoryRepository<>();
    private final List<Envelope> envelopes = new ArrayList<>();
    private final List<SavingsGoal> goals = new ArrayList<>();
    private final List<Runnable> listeners = new ArrayList<>();

    public FinanceService() { seedDemoData(); }

    private static BigDecimal bd(String s) { return new BigDecimal(s); }

    private void seedDemoData() {
        accounts.add(new CashAccount("Cash on hand", bd("4509.50")));
        accounts.add(new EWalletAccount("GCash", bd("10000.00")));
        accounts.add(new SavingsAccount("Savings Bank", bd("15500.00"), bd("5000.00")));

        RecurrenceRule m = RecurrenceRule.MONTHLY;
        bills.save(new Bill("Cloud & Music Subscription", "Spotify + iCloud", bd("349.00"), today.minusDays(2), Priority.FLEXIBLE, m, "Check before renewing next month", false));
        bills.save(new Bill("Meralco Electricity", "Meralco", bd("3420.50"), today.plusDays(2), Priority.ESSENTIAL, m, "Account ending 4821 · Auto-reminder 3 days prior", false));
        bills.save(new Bill("Maynilad Water", "Maynilad", bd("645.00"), today.plusDays(3), Priority.ESSENTIAL, m, "Meter reading verified", false));
        bills.save(new Bill("PLDT Home Fibr", "PLDT", bd("1699.00"), today.plusDays(8), Priority.ESSENTIAL, m, "Plan 1699 · Work-from-home fiber", false));
        bills.save(new Bill("SSS & PhilHealth Voluntary", "Gov Contributions", bd("1860.00"), today.plusDays(12), Priority.IMPORTANT, m, "Quarter contribution coverage", false));
        bills.save(new Bill("Apartment Rent", "Kapitolyo Residences", bd("11500.00"), today.minusDays(1), Priority.ESSENTIAL, m, "Paid via InstaPay bank transfer", true));

        ledger.save(new Expense("Puregold Weekly Pantry", "Groceries", bd("1845.50"), today.minusDays(1), Priority.ESSENTIAL));
        ledger.save(new Income("Mid-Month Sweldo Deposit", "Salary", bd("24000.00"), today.minusDays(2), Priority.IMPORTANT));
        ledger.save(new Expense("Grab to Office", "Commute", bd("320.00"), today.minusDays(3), Priority.ESSENTIAL));
        ledger.save(new Expense("Weekend Kape with Friends", "Dining", bd("480.00"), today.minusDays(4), Priority.FLEXIBLE));

        envelopes.add(new Envelope("Groceries & Palengke", "Weekly market runs, rice, and pantry staples", Priority.ESSENTIAL, bd("7500"), bd("5120.50")));
        envelopes.add(new Envelope("Commute & Grab", "MRT/LRT Beep card, Angkas, and Grab rides", Priority.ESSENTIAL, bd("3200"), bd("1940")));
        envelopes.add(new Envelope("Dining & Kape", "Weekend merienda, coffee dates, and lunches", Priority.FLEXIBLE, bd("5400"), bd("3680")));
        envelopes.add(new Envelope("Family & Pasalubong", "Sunday dinner treats and household gifts", Priority.FLEXIBLE, bd("4000"), bd("2250")));
        envelopes.add(new Envelope("Payday Savings Transfer", "Automated transfer to Emergency & MP2 jars", Priority.IMPORTANT, bd("9600"), bd("6500")));

        goals.add(new SavingsGoal("6-Month Emergency Fund", "Safety cushion for peace of mind", bd("94500"), bd("150000"), today.plusMonths(7), 14));
        goals.add(new SavingsGoal("Boracay Family Trip", "Roundtrip flights & beachfront stay", bd("24500"), bd("35000"), today.plusMonths(4), 8));
        goals.add(new SavingsGoal("MP2 Pag-IBIG Fund", "Long-term savings jar", bd("49000"), bd("115000"), today.plusMonths(14), 5));
    }

    // ---------- observer ----------
    public void onChange(Runnable r) { listeners.add(r); }
    private void fire() { listeners.forEach(Runnable::run); }

    // ---------- calculations (BigDecimal everywhere) ----------
    public BigDecimal cycleIncome() { return monthlyNet.add(sideIncome); }
    public BigDecimal availableMoney() {
        return accounts.stream().map(Account::getBalance).reduce(BigDecimal.ZERO, BigDecimal::add);
    }
    public BigDecimal unpaidBillsTotal() {
        return bills.findAll().stream().filter(b -> !b.isPaid()).map(Bill::getAmount).reduce(BigDecimal.ZERO, BigDecimal::add);
    }
    public BigDecimal totalBills() { return bills.findAll().stream().map(Bill::getAmount).reduce(BigDecimal.ZERO, BigDecimal::add); }
    public BigDecimal settledBills() { return totalBills().subtract(unpaidBillsTotal()); }
    public BigDecimal dueSoonTotal() {
        return bills.findAll().stream().filter(b -> b.status(today) == BillStatus.DUE_SOON || b.status(today) == BillStatus.OVERDUE)
                .map(Bill::getAmount).reduce(BigDecimal.ZERO, BigDecimal::add);
    }
    public BigDecimal savingsAllocation() { return cycleIncome().multiply(SAVINGS_RATE).setScale(2, RoundingMode.HALF_UP); }

    /** Safe-to-Spend total = Available − Unpaid Bills − Savings Allocation (never negative). */
    public BigDecimal safeToSpendTotal() {
        return availableMoney().subtract(unpaidBillsTotal()).subtract(savingsAllocation()).max(BigDecimal.ZERO);
    }
    /** Safe-to-Spend per day = total ÷ remaining days. */
    public BigDecimal safeToSpendPerDay() {
        return safeToSpendTotal().divide(BigDecimal.valueOf(Math.max(1, daysLeft)), 2, RoundingMode.HALF_UP);
    }
    public BigDecimal guide(int percent) {
        return cycleIncome().multiply(BigDecimal.valueOf(percent)).divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_UP);
    }

    // ---------- actions ----------
    public void payBill(Bill b) {
        if (b.isPaid()) throw new IllegalStateException(b.getName() + " is already paid.");
        Account from = pickAccount(b.getAmount());
        from.withdraw(b.getAmount());
        b.markPaid();
        ledger.save(new Expense(b.getName(), "Bills", b.getAmount(), today, b.getPriority()));
        fire();
    }
    public void addBill(Bill b) { bills.save(b); fire(); }

    public void record(Transaction t) {
        if (t instanceof Expense) pickAccount(t.getAmount()).withdraw(t.getAmount());
        else accounts.get(0).deposit(t.getAmount());
        ledger.save(t);
        fire();
    }
    public void updatePayday(BigDecimal net, int days) {
        if (net.signum() <= 0 || days < 1 || days > 31) throw new IllegalArgumentException("Enter a valid income and 1–31 days.");
        monthlyNet = net; daysLeft = days; fire();
    }
    private Account pickAccount(BigDecimal amt) {
        return accounts.stream().filter(a -> a.isSpendable() && a.getBalance().compareTo(amt) >= 0).findFirst()
                .orElseThrow(() -> new IllegalStateException("No wallet has enough funds for " + Fmt.peso(amt) + "."));
    }

    /** Budget Rescue: fund unpaid bills Essential → Important → Flexible until money runs out. */
    public List<String> rescuePlan(BigDecimal available) {
        List<Bill> unpaid = new ArrayList<>();
        bills.findAll().stream().filter(b -> !b.isPaid()).forEach(unpaid::add);
        unpaid.sort(Comparator.comparing(Bill::getPriority).thenComparing(Bill::getDueDate));
        List<String> out = new ArrayList<>();
        BigDecimal left = available, shortfall = BigDecimal.ZERO;
        for (Bill b : unpaid) {
            if (left.compareTo(b.getAmount()) >= 0) {
                left = left.subtract(b.getAmount());
                out.add("PAY      [" + b.getPriority().label() + "] " + b.getName() + " — " + Fmt.peso(b.getAmount()));
            } else {
                shortfall = shortfall.add(b.getAmount());
                out.add("DEFER    [" + b.getPriority().label() + "] " + b.getName() + " — " + Fmt.peso(b.getAmount()) + " (talk to your biller)");
            }
        }
        out.add("");
        out.add("Money left after funded bills: " + Fmt.peso(left));
        out.add("Shortfall on deferred bills:   " + Fmt.peso(shortfall));
        return out;
    }

    // ---------- accessors ----------
    public LocalDate today() { return today; }
    public String getNickname() { return nickname; }
    public int getDaysLeft() { return daysLeft; }
    public BigDecimal getMonthlyNet() { return monthlyNet; }
    public BigDecimal getSideIncome() { return sideIncome; }
    public List<Account> getAccounts() { return accounts; }
    public List<Bill> getBills() { return bills.findAll(); }
    public List<Transaction> getLedger() {
        List<Transaction> l = new ArrayList<>(ledger.findAll());
        Collections.reverse(l);
        l.sort(Comparator.comparing(Transaction::getDate).reversed());
        return l;
    }
    public List<Envelope> getEnvelopes() { return envelopes; }
    public List<SavingsGoal> getGoals() { return goals; }
    public BigDecimal goalsSaved() { return goals.stream().map(SavingsGoal::getSaved).reduce(BigDecimal.ZERO, BigDecimal::add); }
    public BigDecimal goalsTarget() { return goals.stream().map(SavingsGoal::getTarget).reduce(BigDecimal.ZERO, BigDecimal::add); }
}
