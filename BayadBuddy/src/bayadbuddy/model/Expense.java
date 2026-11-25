package bayadbuddy.model;

import java.math.BigDecimal;
import java.time.LocalDate;

public class Expense extends Transaction {
    public Expense(String d, String c, BigDecimal a, LocalDate dt, Priority p) { super(d, c, a, dt, p); }
    @Override public BigDecimal signedAmount() { return getAmount().negate(); }
    @Override public String kind() { return "Expense"; }
}
