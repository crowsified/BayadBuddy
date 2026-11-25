package bayadbuddy.model;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

public class Bill {
    private final String name, provider, note;
    private final BigDecimal amount;
    private final LocalDate dueDate;
    private final Priority priority;
    private final RecurrenceRule rule;
    private boolean paid;

    public Bill(String name, String provider, BigDecimal amount, LocalDate dueDate,
                Priority priority, RecurrenceRule rule, String note, boolean paid) {
        if (name == null || name.isBlank()) throw new IllegalArgumentException("Bill name is required.");
        if (amount == null || amount.signum() <= 0) throw new IllegalArgumentException("Amount must be greater than zero.");
        this.name = name.trim(); this.provider = provider; this.amount = amount; this.dueDate = dueDate;
        this.priority = priority; this.rule = rule; this.note = note; this.paid = paid;
    }

    public long daysUntilDue(LocalDate today) { return ChronoUnit.DAYS.between(today, dueDate); }

    public BillStatus status(LocalDate today) {
        if (paid) return BillStatus.PAID;
        long d = daysUntilDue(today);
        return d < 0 ? BillStatus.OVERDUE : d <= 3 ? BillStatus.DUE_SOON : BillStatus.UPCOMING;
    }

    /** Guards against double payment. */
    public void markPaid() {
        if (paid) throw new IllegalStateException(name + " is already paid.");
        paid = true;
    }

    public LocalDate nextDueDate() { return rule.next(dueDate); }

    public String getName() { return name; }
    public String getProvider() { return provider; }
    public String getNote() { return note; }
    public BigDecimal getAmount() { return amount; }
    public LocalDate getDueDate() { return dueDate; }
    public Priority getPriority() { return priority; }
    public RecurrenceRule getRule() { return rule; }
    public boolean isPaid() { return paid; }
}
