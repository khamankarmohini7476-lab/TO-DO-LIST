package model;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * Represents a professional or project-related work task.
 * Demonstrates Inheritance and Polymorphism by extending Task.
 */
public class WorkTask extends Task {
    private static final long serialVersionUID = 1L;

    private String deliverableType;

    public WorkTask(String title, String description, String category,
                    LocalDate dueDate, TaskPriority priority, TaskStatus status) {
        super(title, description, category, dueDate, priority, status);
        this.deliverableType = "Deliverable";
    }

    public WorkTask(String id, String title, String description, String category,
                    LocalDate dueDate, LocalDateTime createdDate,
                    TaskPriority priority, TaskStatus status, String deliverableType) {
        super(id, title, description, category, dueDate, createdDate, priority, status);
        this.deliverableType = (deliverableType == null || deliverableType.trim().isEmpty())
                ? "Deliverable"
                : deliverableType.trim();
    }

    public String getDeliverableType() {
        return deliverableType;
    }

    public void setDeliverableType(String deliverableType) {
        this.deliverableType = (deliverableType == null || deliverableType.trim().isEmpty())
                ? "Deliverable"
                : deliverableType.trim();
    }

    @Override
    public String getTaskTypeLabel() {
        return "Work Task";
    }

    @Override
    public int getUrgencyWeight() {
        int base = getPriority().getWeight() * 10;
        if (isOverdue()) {
            return base + 24;
        }
        if (isDueToday()) {
            return base + 14;
        }
        return base + 3;
    }

    @Override
    public String getSummaryBadge() {
        return "Work: " + deliverableType;
    }
}
