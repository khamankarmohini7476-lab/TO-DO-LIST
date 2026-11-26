package model;

import java.io.Serializable;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Objects;
import java.util.UUID;

/**
 * Abstract base class representing a task in TaskBloom.
 * Demonstrates:
 * - Abstraction (abstract methods implemented by concrete subclasses)
 * - Encapsulation (private fields with validated getters and setters)
 * - Serialization (implements Serializable for local file persistence)
 */
public abstract class Task implements Serializable, Comparable<Task> {
    private static final long serialVersionUID = 1L;

    public static final String[] DEFAULT_CATEGORIES = {
        "Study", "Personal", "Work", "Shopping", "Other"
    };

    private final String id;
    private String title;
    private String description;
    private String category;
    private LocalDate dueDate;
    private final LocalDateTime createdDate;
    private LocalDate completedDate;
    private TaskPriority priority;
    private TaskStatus status;

    /**
     * Constructs a new Task with a generated unique ID.
     */
    protected Task(String title, String description, String category,
                   LocalDate dueDate, TaskPriority priority, TaskStatus status) {
        this(UUID.randomUUID().toString(), title, description, category,
             dueDate, LocalDateTime.now(), priority, status);
    }

    /**
     * Constructs a Task with an explicit ID and creation timestamp (used when converting or restoring).
     */
    protected Task(String id, String title, String description, String category,
                   LocalDate dueDate, LocalDateTime createdDate,
                   TaskPriority priority, TaskStatus status) {
        if (id == null || id.trim().isEmpty()) {
            throw new IllegalArgumentException("Task ID cannot be empty.");
        }
        this.id = id;
        this.createdDate = createdDate != null ? createdDate : LocalDateTime.now();
        setTitle(title);
        setDescription(description);
        setCategory(category);
        setDueDate(dueDate);
        setPriority(priority);
        setStatus(status);
    }

    // --- Abstract methods for Polymorphism ---

    /**
     * Returns the domain-specific type label for this task subclass.
     */
    public abstract String getTaskTypeLabel();

    /**
     * Computes a polymorphic urgency score combining priority, due date, and task type.
     */
    public abstract int getUrgencyWeight();

    /**
     * Returns a short contextual badge describing the task's specialized nature.
     */
    public abstract String getSummaryBadge();

    // --- Encapsulated Getters and Validated Setters ---

    public String getId() {
        return id;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        if (title == null || title.trim().isEmpty()) {
            throw new IllegalArgumentException("Task title cannot be empty.");
        }
        this.title = title.trim();
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description == null ? "" : description.trim();
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        if (category == null || category.trim().isEmpty()) {
            throw new IllegalArgumentException("Category must be selected.");
        }
        this.category = category.trim();
    }

    public LocalDate getDueDate() {
        return dueDate;
    }

    public void setDueDate(LocalDate dueDate) {
        if (dueDate == null) {
            throw new IllegalArgumentException("Due date must be valid.");
        }
        this.dueDate = dueDate;
    }

    public LocalDateTime getCreatedDate() {
        return createdDate;
    }

    public LocalDate getCompletedDate() {
        return completedDate;
    }

    public void setCompletedDate(LocalDate completedDate) {
        this.completedDate = completedDate;
    }

    public TaskPriority getPriority() {
        return priority;
    }

    public void setPriority(TaskPriority priority) {
        if (priority == null) {
            throw new IllegalArgumentException("Priority must be selected.");
        }
        this.priority = priority;
    }

    public TaskStatus getStatus() {
        return status;
    }

    public void setStatus(TaskStatus status) {
        if (status == null) {
            throw new IllegalArgumentException("Status must be selected.");
        }
        this.status = status;
        if (status == TaskStatus.COMPLETED && this.completedDate == null) {
            this.completedDate = LocalDate.now();
        } else if (status != TaskStatus.COMPLETED) {
            this.completedDate = null;
        }
    }

    // --- Behavioral Helper Methods ---

    public boolean isCompleted() {
        return status == TaskStatus.COMPLETED;
    }

    public boolean isOverdue() {
        return !isCompleted() && dueDate.isBefore(LocalDate.now());
    }

    public boolean isDueToday() {
        return dueDate.equals(LocalDate.now());
    }

    public boolean isCompletedToday() {
        return isCompleted() && completedDate != null && completedDate.equals(LocalDate.now());
    }

    public void markCompleted() {
        setStatus(TaskStatus.COMPLETED);
    }

    public void restoreToPending() {
        setStatus(TaskStatus.PENDING);
    }

    /**
     * Checks if the task matches a text search query in title or description.
     */
    public boolean matchesQuery(String query) {
        if (query == null || query.trim().isEmpty()) {
            return true;
        }
        String q = query.trim().toLowerCase();
        return title.toLowerCase().contains(q) || description.toLowerCase().contains(q);
    }

    /**
     * Overloaded method: checks if the task matches both a text query and a category filter.
     */
    public boolean matchesQuery(String query, String categoryFilter) {
        boolean textMatch = matchesQuery(query);
        if (categoryFilter == null || categoryFilter.equalsIgnoreCase("All")) {
            return textMatch;
        }
        return textMatch && category.equalsIgnoreCase(categoryFilter);
    }

    @Override
    public int compareTo(Task other) {
        int dateCmp = this.dueDate.compareTo(other.dueDate);
        if (dateCmp != 0) {
            return dateCmp;
        }
        return Integer.compare(other.getUrgencyWeight(), this.getUrgencyWeight());
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Task)) return false;
        Task task = (Task) o;
        return Objects.equals(id, task.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }
}
