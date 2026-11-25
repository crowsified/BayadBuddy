package bayadbuddy.model;

import java.math.BigDecimal;
import java.math.RoundingMode;

/** A category spending limit (monthly budget "envelope"). */
public class Envelope {
    private final String name, description;
    private final Priority priority;
    private BigDecimal cap, spent;

    public Envelope(String name, String description, Priority priority, BigDecimal cap, BigDecimal spent) {
        this.name = name; this.description = description; this.priority = priority; this.cap = cap; this.spent = spent;
    }
    public void spend(BigDecimal a) { spent = spent.add(a); }
    public void setCap(BigDecimal c) { if (c.signum() <= 0) throw new IllegalArgumentException("Cap must be positive."); cap = c; }
    public BigDecimal remaining() { return cap.subtract(spent); }
    public double usage() { return spent.divide(cap, 4, RoundingMode.HALF_UP).doubleValue(); }
    public String getName() { return name; }
    public String getDescription() { return description; }
    public Priority getPriority() { return priority; }
    public BigDecimal getCap() { return cap; }
    public BigDecimal getSpent() { return spent; }
}
