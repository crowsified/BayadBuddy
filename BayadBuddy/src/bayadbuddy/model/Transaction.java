package bayadbuddy.model;

import java.math.BigDecimal;
import java.time.LocalDate;

public abstract class Transaction {
    private final String description, category;
    private final BigDecimal amount;
    private final LocalDate date;
    private final Priority priority;

    protected Transaction(String description, String category, BigDecimal amount, LocalDate date, Priority priority) {
        if (amount == null || amount.signum() <= 0) throw new IllegalArgumentException("Amount must be greater than zero.");
        if (description == null || description.isBlank()) throw new IllegalArgumentException("Description is required.");
        this.description = description.trim(); this.category = category; this.amount = amount;
        this.date = date; this.priority = priority;
    }
    public abstract BigDecimal signedAmount();   // polymorphic: +income / -expense
    public abstract String kind();

    public String getDescription() { return description; }
    public String getCategory() { return category; }
    public BigDecimal getAmount() { return amount; }
    public LocalDate getDate() { return date; }
    public Priority getPriority() { return priority; }
}
