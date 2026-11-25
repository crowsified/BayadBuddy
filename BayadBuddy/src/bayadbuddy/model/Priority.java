package bayadbuddy.model;

/** Budget Rescue priority levels (Essential > Important > Flexible). */
public enum Priority {
    ESSENTIAL("Essential"), IMPORTANT("Important"), FLEXIBLE("Flexible");
    private final String label;
    Priority(String label) { this.label = label; }
    public String label() { return label; }
}
