package bayadbuddy.model;

import java.math.BigDecimal;

public class CashAccount extends Account {
    public CashAccount(String name, BigDecimal opening) { super(name, opening); }
    @Override public String type() { return "Cash"; }
}
