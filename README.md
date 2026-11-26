# TaskBloom – Smart To-Do List Manager

A modern, offline Java Swing desktop productivity dashboard featuring a **Pastel Lavender** UI theme, Light & Dark modes, local Java Object Serialization, and a clean demonstration of all four pillars of Object-Oriented Programming (OOP).

---

## Features

- **Dashboard**: Welcome banner, 4 live pastel statistic cards (Total, Completed, Pending, Overdue), custom completion progress bar, Today's Tasks, and Upcoming Deadlines.
- **Full Task CRUD**: Create, edit, view details, complete/restore, and delete tasks with input validation and delete confirmation dialogs.
- **Search, Filter & Sort**: Real-time search across title and description; filter by All, Pending, In Progress, Completed, Overdue, or High Priority; sort by Due Date, Priority, or Creation Date.
- **My Day**: Focused daily workspace with daily completion progress and quick "Add Task for Today" button.
- **Upcoming**: Tasks grouped into Overdue (highlighted), Today, Tomorrow, Next 7 Days, and Later.
- **Completed**: Review completed tasks, inspect details, restore to pending, or delete.
- **Categories**: Organize and filter tasks across Study, Personal, Work, Shopping, and Other.
- **Settings & Themes**: Switch between Pastel Lavender Light Mode and Dark Mode, persist default startup theme, restore sample tasks, or clear all data with confirmation.
- **Offline Persistence**: Automatic serialization to `data/tasks.dat` after every operation, with corrupted-file backup protection.

---

## Project Structure

```
TaskBloom/
├── src/
│   ├── Main.java
│   ├── model/
│   │   ├── Task.java
│   │   ├── AcademicTask.java
│   │   ├── PersonalTask.java
│   │   ├── WorkTask.java
│   │   ├── TaskPriority.java
│   │   └── TaskStatus.java
│   ├── service/
│   │   ├── StorageService.java
│   │   ├── FileStorageService.java
│   │   ├── StorageException.java
│   │   └── TaskManager.java
│   ├── ui/
│   │   ├── MainFrame.java
│   │   ├── DashboardPanel.java
│   │   ├── AllTasksPanel.java
│   │   ├── MyDayPanel.java
│   │   ├── UpcomingPanel.java
│   │   ├── CompletedPanel.java
│   │   ├── CategoriesPanel.java
│   │   ├── SettingsPanel.java
│   │   ├── TaskDialog.java
│   │   └── UIUtils.java
│   ├── components/
│   │   ├── IconDrawer.java
│   │   ├── ProgressPanel.java
│   │   ├── RoundedButton.java
│   │   ├── RoundedPanel.java
│   │   ├── Sidebar.java
│   │   ├── StatCard.java
│   │   └── TaskCard.java
│   └── theme/
│       └── ThemeManager.java
├── data/
└── README.md
```

---

## OOP Concepts Demonstrated

1. **Encapsulation**:
   - All fields in `Task`, `AcademicTask`, `PersonalTask`, `WorkTask`, and `TaskManager` are `private`.
   - Public getters and setters validate inputs (e.g., rejecting empty titles, null due dates, or missing priorities/categories with `IllegalArgumentException`).
2. **Inheritance**:
   - `AcademicTask`, `PersonalTask`, and `WorkTask` extend the abstract `Task` base class, inheriting shared attributes and behaviors while adding specialized fields (`academicFocus`, `contextTag`, `deliverableType`).
3. **Polymorphism**:
   - `TaskManager` and `TaskCard` operate on `Task` references while invoking overridden methods (`getTaskTypeLabel()`, `getUrgencyWeight()`, `getSummaryBadge()`).
   - Method overloading is demonstrated in `Task.matchesQuery(...)` and `TaskManager.createTask(...)` / `filterTasks(...)`.
4. **Abstraction**:
   - `Task` is an `abstract` class defining abstract contracts for subclasses.
   - `StorageService` is an `interface` decoupling `TaskManager` from `FileStorageService`.

---

## Requirements

- **Java 17 or newer** (tested on OpenJDK 25)
- No external libraries or database required.

---

## How to Compile and Run

From inside the `TaskBloom` directory:

### Windows (PowerShell)
```powershell
mkdir out -Force
javac -d out (Get-ChildItem -Path src -Filter *.java -Recurse | ForEach-Object { $_.FullName })
java -cp out Main
```

### macOS / Linux
```bash
mkdir -p out
javac -d out $(find src -name "*.java")
java -cp out Main
```

> **Note**: On first launch, TaskBloom automatically creates the `data/` directory and seeds 7 sample tasks for demonstration. All subsequent changes are saved to `data/tasks.dat`.
