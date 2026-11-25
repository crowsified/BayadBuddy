package bayadbuddy.model;

import java.math.BigDecimal;
import java.time.LocalDate;

public class Income extends Transaction {
    public Income(String d, String c, BigDecimal a, LocalDate dt, Priority p) { super(d, c, a, dt, p); }
    @Override public BigDecimal signedAmount() { return getAmount(); }
    @Override public String kind() { return "Income"; }
}
