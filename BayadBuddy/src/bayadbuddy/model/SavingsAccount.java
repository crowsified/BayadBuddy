package bayadbuddy.model;

import java.math.BigDecimal;

/** Savings keeps a locked minimum and is not used for daily spending. */
public class SavingsAccount extends Account {
    private final BigDecimal lockedAmount;
    public SavingsAccount(String name, BigDecimal opening, BigDecimal locked) { super(name, opening); this.lockedAmount = locked; }
    @Override protected boolean canWithdraw(BigDecimal a) { return getBalance().subtract(a).compareTo(lockedAmount) >= 0; }
    @Override public boolean isSpendable() { return false; }
    @Override public String type() { return "Savings"; }
}
