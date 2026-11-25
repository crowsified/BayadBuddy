package bayadbuddy.model;

import java.math.BigDecimal;

public class EWalletAccount extends Account {
    public EWalletAccount(String name, BigDecimal opening) { super(name, opening); }
    @Override public String type() { return "E-Wallet"; }
}
