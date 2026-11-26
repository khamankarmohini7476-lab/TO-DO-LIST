package model;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * Represents a college/academic task (e.g., assignments, exams, study goals).
 * Demonstrates Inheritance and Polymorphism by extending Task.
 */
public class AcademicTask extends Task {
    private static final long serialVersionUID = 1L;

    private String academicFocus;

    public AcademicTask(String title, String description, String category,
                        LocalDate dueDate, TaskPriority priority, TaskStatus status) {
        super(title, description, category, dueDate, priority, status);
        this.academicFocus = "Coursework";
    }

    public AcademicTask(String id, String title, String description, String category,
                        LocalDate dueDate, LocalDateTime createdDate,
                        TaskPriority priority, TaskStatus status, String academicFocus) {
        super(id, title, description, category, dueDate, createdDate, priority, status);
        setAcademicFocus(academicFocus);
    }

    public String getAcademicFocus() {
        return academicFocus;
    }

    public void setAcademicFocus(String academicFocus) {
        this.academicFocus = (academicFocus == null || academicFocus.trim().isEmpty())
                ? "Coursework"
                : academicFocus.trim();
    }

    @Override
    public String getTaskTypeLabel() {
        return "Academic Task";
    }

    @Override
    public int getUrgencyWeight() {
        int base = getPriority().getWeight() * 10;
        if (isOverdue()) {
            return base + 25;
        }
        if (isDueToday()) {
            return base + 15;
        }
        return base + 5; // Academic deadlines carry slightly higher baseline urgency
    }

    @Override
    public String getSummaryBadge() {
        return "Study Focus: " + academicFocus;
    }
}
