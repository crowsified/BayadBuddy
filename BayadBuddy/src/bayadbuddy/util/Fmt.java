package bayadbuddy.util;

import java.math.BigDecimal;

/** Formatting helpers (kept out of the model so models stay UI-agnostic). */
public final class Fmt {
    private Fmt() {}
    public static String peso(BigDecimal v) { return String.format("₱%,.2f", v); }
    public static String pesoWhole(BigDecimal v) { return String.format("₱%,.0f", v); }
}
