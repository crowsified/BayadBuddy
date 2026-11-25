package bayadbuddy.model;

import java.math.BigDecimal;

/** Abstract base for all fund sources. Balance is ENCAPSULATED: only deposit()/withdraw() change it. */
public abstract class Account {
    private final String name;
    private BigDecimal balance;

    protected Account(String name, BigDecimal opening) {
        this.name = name;
        this.balance = opening;
    }

    public void deposit(BigDecimal amount) {
        requirePositive(amount);
        balance = balance.add(amount);
    }

    public void withdraw(BigDecimal amount) {
        requirePositive(amount);
        if (!canWithdraw(amount)) throw new IllegalStateException("Not enough available funds in " + name + ".");
        balance = balance.subtract(amount);
    }

    /** Polymorphic rule: each account type may restrict withdrawals differently. */
    protected boolean canWithdraw(BigDecimal amount) { return balance.compareTo(amount) >= 0; }

    /** Can this account be used for everyday spending / paying bills? */
    public boolean isSpendable() { return true; }

    public abstract String type();

    public String getName() { return name; }
    public BigDecimal getBalance() { return balance; }

    private static void requirePositive(BigDecimal a) {
        if (a == null || a.signum() <= 0) throw new IllegalArgumentException("Amount must be greater than zero.");
    }
}
