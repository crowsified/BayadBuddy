package bayadbuddy.model;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

public class SavingsGoal {
    private final String name, description;
    private final BigDecimal target;
    private final LocalDate deadline;
    private BigDecimal saved;
    private final int streakWeeks;

    public SavingsGoal(String name, String description, BigDecimal saved, BigDecimal target, LocalDate deadline, int streakWeeks) {
        this.name = name; this.description = description; this.saved = saved;
        this.target = target; this.deadline = deadline; this.streakWeeks = streakWeeks;
    }
    public void contribute(BigDecimal amount) {
        if (amount.signum() <= 0) throw new IllegalArgumentException("Amount must be greater than zero.");
        saved = saved.add(amount);
    }
    public BigDecimal remaining() { return target.subtract(saved).max(BigDecimal.ZERO); }
    public double progress() { return saved.divide(target, 4, RoundingMode.HALF_UP).doubleValue(); }
    public BigDecimal monthlyNeeded(LocalDate today) {
        long months = Math.max(1, ChronoUnit.MONTHS.between(today, deadline));
        return remaining().divide(BigDecimal.valueOf(months), 2, RoundingMode.HALF_UP);
    }
    public String getName() { return name; }
    public String getDescription() { return description; }
    public BigDecimal getSaved() { return saved; }
    public BigDecimal getTarget() { return target; }
    public LocalDate getDeadline() { return deadline; }
    public int getStreakWeeks() { return streakWeeks; }
}
