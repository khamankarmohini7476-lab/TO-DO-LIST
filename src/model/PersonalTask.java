package model;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * Represents a personal, shopping, or general life task.
 * Demonstrates Inheritance and Polymorphism by extending Task.
 */
public class PersonalTask extends Task {
    private static final long serialVersionUID = 1L;

    private String contextTag;

    public PersonalTask(String title, String description, String category,
                        LocalDate dueDate, TaskPriority priority, TaskStatus status) {
        super(title, description, category, dueDate, priority, status);
        this.contextTag = deriveDefaultContext(category);
    }

    public PersonalTask(String id, String title, String description, String category,
                        LocalDate dueDate, LocalDateTime createdDate,
                        TaskPriority priority, TaskStatus status, String contextTag) {
        super(id, title, description, category, dueDate, createdDate, priority, status);
        this.contextTag = (contextTag == null || contextTag.trim().isEmpty())
                ? deriveDefaultContext(category)
                : contextTag.trim();
    }

    private String deriveDefaultContext(String category) {
        if ("Shopping".equalsIgnoreCase(category)) {
            return "Errands & List";
        }
        if ("Other".equalsIgnoreCase(category)) {
            return "General";
        }
        return "Life & Wellness";
    }

    public String getContextTag() {
        return contextTag;
    }

    public void setContextTag(String contextTag) {
        this.contextTag = (contextTag == null || contextTag.trim().isEmpty())
                ? deriveDefaultContext(getCategory())
                : contextTag.trim();
    }

    @Override
    public String getTaskTypeLabel() {
        return "Personal Task";
    }

    @Override
    public int getUrgencyWeight() {
        int base = getPriority().getWeight() * 10;
        if (isOverdue()) {
            return base + 20;
        }
        if (isDueToday()) {
            return base + 10;
        }
        return base;
    }

    @Override
    public String getSummaryBadge() {
        return contextTag;
    }
}
