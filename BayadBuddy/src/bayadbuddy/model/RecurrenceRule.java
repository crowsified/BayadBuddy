package bayadbuddy.model;

import java.time.LocalDate;

public interface RecurrenceRule {
    /** @return next due date, or null if the bill does not repeat. */
    LocalDate next(LocalDate current);
    String label();

    RecurrenceRule ONE_TIME = new RecurrenceRule() {
        public LocalDate next(LocalDate c) { return null; }
        public String label() { return "One-time"; }
    };
    RecurrenceRule WEEKLY = new RecurrenceRule() {
        public LocalDate next(LocalDate c) { return c.plusWeeks(1); }
        public String label() { return "Weekly"; }
    };
    /** plusMonths() already handles month-end dates and leap years. */
    RecurrenceRule MONTHLY = new RecurrenceRule() {
        public LocalDate next(LocalDate c) { return c.plusMonths(1); }
        public String label() { return "Monthly"; }
    };
}
