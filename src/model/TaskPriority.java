package model;

/**
 * Represents the priority level of a task.
 * Demonstrates encapsulation of priority metadata such as display label and sort weight.
 */
public enum TaskPriority {
    LOW("Low", 1),
    MEDIUM("Medium", 2),
    HIGH("High", 3);

    private final String label;
    private final int weight;

    TaskPriority(String label, int weight) {
        this.label = label;
        this.weight = weight;
    }

    public String getLabel() {
        return label;
    }

    public int getWeight() {
        return weight;
    }

    @Override
    public String toString() {
        return label;
    }
}
