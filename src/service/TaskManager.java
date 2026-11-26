package service;

import model.*;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

/**
 * Central service managing Task objects, filtering, sorting, statistics, and persistence.
 * Demonstrates:
 * - Polymorphism (handles AcademicTask, PersonalTask, WorkTask via Task reference)
 * - Method Overloading (createTask, filterTasks)
 * - Collections, ArrayList, Lambdas, and Exception Handling
 */
public class TaskManager {

    public enum FilterType {
        ALL("All Tasks"),
        PENDING("Pending"),
        IN_PROGRESS("In Progress"),
        COMPLETED("Completed"),
        OVERDUE("Overdue"),
        HIGH_PRIORITY("High Priority");

        private final String label;

        FilterType(String label) {
            this.label = label;
        }

        public String getLabel() {
            return label;
        }

        @Override
        public String toString() {
            return label;
        }
    }

    public enum SortType {
        DUE_DATE("Due Date"),
        PRIORITY("Priority"),
        CREATION_DATE("Creation Date");

        private final String label;

        SortType(String label) {
            this.label = label;
        }

        public String getLabel() {
            return label;
        }

        @Override
        public String toString() {
            return label;
        }
    }

    private final List<Task> tasks;
    private final StorageService storageService;
    private String lastLoadError;

    public TaskManager(StorageService storageService) {
        this.storageService = Objects.requireNonNull(storageService, "StorageService cannot be null.");
        this.tasks = new ArrayList<>();
        loadInitialData();
    }

    private void loadInitialData() {
        if (!storageService.hasSavedData()) {
            seedSampleTasks();
            try {
                storageService.saveTasks(tasks);
            } catch (StorageException e) {
                lastLoadError = e.getMessage();
            }
            return;
        }

        try {
            List<Task> loaded = storageService.loadTasks();
            tasks.clear();
            Set<String> seenIds = new HashSet<>();
            for (Task t : loaded) {
                if (seenIds.add(t.getId())) {
                    tasks.add(t);
                }
            }
        } catch (StorageException e) {
            lastLoadError = e.getMessage();
        }
    }

    public String getLastLoadError() {
        return lastLoadError;
    }

    public void clearLastLoadError() {
        lastLoadError = null;
    }

    // --- Polymorphic Factory & Overloaded Creation Methods ---

    public Task createTask(String title, String description, String category,
                           LocalDate dueDate, TaskPriority priority, TaskStatus status) {
        if ("Study".equalsIgnoreCase(category)) {
            return new AcademicTask(title, description, category, dueDate, priority, status);
        } else if ("Work".equalsIgnoreCase(category)) {
            return new WorkTask(title, description, category, dueDate, priority, status);
        } else {
            return new PersonalTask(title, description, category, dueDate, priority, status);
        }
    }

    /**
     * Overloaded factory method preserving ID and creation date when editing a task.
     */
    public Task createTask(String id, LocalDateTime createdDate, String title, String description,
                           String category, LocalDate dueDate, TaskPriority priority, TaskStatus status) {
        if ("Study".equalsIgnoreCase(category)) {
            return new AcademicTask(id, title, description, category, dueDate, createdDate, priority, status, "Coursework");
        } else if ("Work".equalsIgnoreCase(category)) {
            return new WorkTask(id, title, description, category, dueDate, createdDate, priority, status, "Deliverable");
        } else {
            return new PersonalTask(id, title, description, category, dueDate, createdDate, priority, status, null);
        }
    }

    // --- CRUD Operations with Automatic Persistence ---

    public void addTask(Task task) throws StorageException {
        if (task == null) {
            throw new IllegalArgumentException("Task cannot be null.");
        }
        boolean duplicate = tasks.stream().anyMatch(t -> t.getId().equals(task.getId()));
        if (duplicate) {
            throw new IllegalArgumentException("A task with this ID already exists.");
        }
        tasks.add(task);
        save();
    }

    public void updateTask(Task updatedTask) throws StorageException {
        if (updatedTask == null) {
            throw new IllegalArgumentException("Updated task cannot be null.");
        }
        for (int i = 0; i < tasks.size(); i++) {
            if (tasks.get(i).getId().equals(updatedTask.getId())) {
                tasks.set(i, updatedTask);
                save();
                return;
            }
        }
        throw new IllegalArgumentException("Task not found for update.");
    }

    public void deleteTask(String taskId) throws StorageException {
        boolean removed = tasks.removeIf(t -> t.getId().equals(taskId));
        if (removed) {
            save();
        }
    }

    public void toggleComplete(Task task) throws StorageException {
        if (task == null) return;
        if (task.isCompleted()) {
            task.restoreToPending();
        } else {
            task.markCompleted();
        }
        save();
    }

    public void restoreTask(Task task) throws StorageException {
        if (task == null) return;
        task.restoreToPending();
        save();
    }

    public void clearAllTasks() throws StorageException {
        tasks.clear();
        storageService.clearTasks();
        save();
    }

    public void loadSampleTasks() throws StorageException {
        seedSampleTasks();
        save();
    }

    private void save() throws StorageException {
        storageService.saveTasks(tasks);
    }

    public List<Task> getAllTasks() {
        return Collections.unmodifiableList(tasks);
    }

    // --- Overloaded Filtering & Sorting ---

    public List<Task> filterTasks(String searchQuery, FilterType filterType, SortType sortType) {
        return filterTasks(searchQuery, filterType, "All", sortType);
    }

    public List<Task> filterTasks(String searchQuery, FilterType filterType, String category, SortType sortType) {
        List<Task> result = tasks.stream()
                .filter(t -> t.matchesQuery(searchQuery, category))
                .filter(t -> matchesFilterType(t, filterType))
                .collect(Collectors.toCollection(ArrayList::new));

        sortTasks(result, sortType);
        return result;
    }

    private boolean matchesFilterType(Task t, FilterType filterType) {
        if (filterType == null || filterType == FilterType.ALL) {
            return true;
        }
        switch (filterType) {
            case PENDING:
                return t.getStatus() == TaskStatus.PENDING;
            case IN_PROGRESS:
                return t.getStatus() == TaskStatus.IN_PROGRESS;
            case COMPLETED:
                return t.isCompleted();
            case OVERDUE:
                return t.isOverdue();
            case HIGH_PRIORITY:
                return t.getPriority() == TaskPriority.HIGH;
            default:
                return true;
        }
    }

    public void sortTasks(List<Task> list, SortType sortType) {
        if (sortType == null) {
            Collections.sort(list);
            return;
        }
        switch (sortType) {
            case DUE_DATE:
                list.sort(Comparator.comparing(Task::getDueDate)
                        .thenComparing(Comparator.comparingInt(Task::getUrgencyWeight).reversed()));
                break;
            case PRIORITY:
                list.sort(Comparator.comparingInt((Task t) -> t.getPriority().getWeight()).reversed()
                        .thenComparing(Task::getDueDate));
                break;
            case CREATION_DATE:
                list.sort(Comparator.comparing(Task::getCreatedDate).reversed());
                break;
        }
    }

    // --- Dashboard & Page-Specific Queries ---

    public int getTotalCount() {
        return tasks.size();
    }

    public int getCompletedCount() {
        return (int) tasks.stream().filter(Task::isCompleted).count();
    }

    public int getPendingCount() {
        return (int) tasks.stream().filter(t -> !t.isCompleted()).count();
    }

    public int getOverdueCount() {
        return (int) tasks.stream().filter(Task::isOverdue).count();
    }

    public int getCompletionPercentage() {
        if (tasks.isEmpty()) return 0;
        return (int) Math.round((getCompletedCount() * 100.0) / tasks.size());
    }

    public List<Task> getTodaysTasks() {
        List<Task> list = tasks.stream()
                .filter(Task::isDueToday)
                .collect(Collectors.toCollection(ArrayList::new));
        sortTasks(list, SortType.PRIORITY);
        return list;
    }

    public List<Task> getUpcomingDeadlines(int limit) {
        LocalDate today = LocalDate.now();
        return tasks.stream()
                .filter(t -> !t.isCompleted() && !t.getDueDate().isBefore(today))
                .sorted(Comparator.comparing(Task::getDueDate)
                        .thenComparing(Comparator.comparingInt(Task::getUrgencyWeight).reversed()))
                .limit(limit)
                .collect(Collectors.toList());
    }

    public List<Task> getOverdueTasks() {
        List<Task> list = tasks.stream()
                .filter(Task::isOverdue)
                .collect(Collectors.toCollection(ArrayList::new));
        sortTasks(list, SortType.DUE_DATE);
        return list;
    }

    public List<Task> getTomorrowTasks() {
        LocalDate tomorrow = LocalDate.now().plusDays(1);
        List<Task> list = tasks.stream()
                .filter(t -> !t.isCompleted() && t.getDueDate().equals(tomorrow))
                .collect(Collectors.toCollection(ArrayList::new));
        sortTasks(list, SortType.PRIORITY);
        return list;
    }

    public List<Task> getNext7DaysTasks() {
        LocalDate tomorrow = LocalDate.now().plusDays(1);
        LocalDate weekEnd = LocalDate.now().plusDays(7);
        List<Task> list = tasks.stream()
                .filter(t -> !t.isCompleted()
                        && t.getDueDate().isAfter(tomorrow)
                        && !t.getDueDate().isAfter(weekEnd))
                .collect(Collectors.toCollection(ArrayList::new));
        sortTasks(list, SortType.DUE_DATE);
        return list;
    }

    public List<Task> getLaterTasks() {
        LocalDate weekEnd = LocalDate.now().plusDays(7);
        List<Task> list = tasks.stream()
                .filter(t -> !t.isCompleted() && t.getDueDate().isAfter(weekEnd))
                .collect(Collectors.toCollection(ArrayList::new));
        sortTasks(list, SortType.DUE_DATE);
        return list;
    }

    public List<Task> getCompletedTasks() {
        List<Task> list = tasks.stream()
                .filter(Task::isCompleted)
                .collect(Collectors.toCollection(ArrayList::new));
        sortTasks(list, SortType.CREATION_DATE);
        return list;
    }

    public int getCategoryCount(String category) {
        return (int) tasks.stream()
                .filter(t -> t.getCategory().equalsIgnoreCase(category))
                .count();
    }

    public List<Task> getTasksByCategory(String category, String searchQuery) {
        return filterTasks(searchQuery, FilterType.ALL, category, SortType.DUE_DATE);
    }

    // --- Sample Tasks for Demonstration ---

    private void seedSampleTasks() {
        tasks.clear();
        LocalDate today = LocalDate.now();

        tasks.add(new AcademicTask(
                "Submit Java OOP Mini-Project",
                "Finalize TaskBloom Swing GUI, test serialization, and prepare OOP concept explanation.",
                "Study",
                today,
                TaskPriority.HIGH,
                TaskStatus.IN_PROGRESS
        ));

        tasks.add(new AcademicTask(
                "Review Data Structures Notes",
                "Revise binary search trees, AVL rotations, and graph traversal algorithms.",
                "Study",
                today.plusDays(2),
                TaskPriority.MEDIUM,
                TaskStatus.PENDING
        ));

        tasks.add(new WorkTask(
                "Prepare Weekly Sprint Slides",
                "Summarize completed UI milestones and upcoming QA tasks for team review.",
                "Work",
                today.plusDays(1),
                TaskPriority.HIGH,
                TaskStatus.PENDING
        ));

        tasks.add(new PersonalTask(
                "Morning Yoga & Hydration",
                "30-minute stretching routine and 2L water goal for the day.",
                "Personal",
                today,
                TaskPriority.LOW,
                TaskStatus.COMPLETED
        ));

        tasks.add(new PersonalTask(
                "Buy Stationery & Coffee Beans",
                "Pick up lavender sticky notes, gel pens, and medium roast beans.",
                "Shopping",
                today.plusDays(4),
                TaskPriority.LOW,
                TaskStatus.PENDING
        ));

        tasks.add(new AcademicTask(
                "Return Library Reference Book",
                "Return 'Effective Java' to the central college library before fine accrues.",
                "Study",
                today.minusDays(2),
                TaskPriority.HIGH,
                TaskStatus.PENDING
        ));

        tasks.add(new PersonalTask(
                "Plan Weekend Study Group",
                "Coordinate time slot and room booking with classmates.",
                "Other",
                today.plusDays(10),
                TaskPriority.MEDIUM,
                TaskStatus.PENDING
        ));
    }
}
