package ui;

import components.*;
import model.Task;
import service.FileStorageService;
import service.StorageException;
import service.TaskManager;
import theme.ThemeManager;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import java.awt.*;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

/**
 * Main application frame for TaskBloom – Smart To-Do List Manager.
 * Coordinates sidebar navigation, top header, search, theme toggling, and all pages.
 */
public class MainFrame extends JFrame implements ThemeManager.ThemeChangeListener, TaskCard.TaskActionListener {
    private static final DateTimeFormatter HEADER_DATE_FMT = DateTimeFormatter.ofPattern("EEEE, MMMM dd, yyyy");

    private final TaskManager taskManager;
    private final Sidebar sidebar;
    private final JPanel rootPanel;
    private final JPanel mainArea;
    private final JPanel headerPanel;
    private final JLabel headerTitleLabel;
    private final JLabel headerDateLabel;
    private final RoundedPanel searchBox;
    private final JLabel searchIconLabel;
    private final JTextField searchField;
    private final RoundedButton addTaskBtn;
    private final RoundedButton themeToggleBtn;

    private final CardLayout cardLayout;
    private final JPanel contentCards;

    private final DashboardPanel dashboardPanel;
    private final AllTasksPanel allTasksPanel;
    private final MyDayPanel myDayPanel;
    private final UpcomingPanel upcomingPanel;
    private final CompletedPanel completedPanel;
    private final CategoriesPanel categoriesPanel;
    private final SettingsPanel settingsPanel;

    public MainFrame() {
        super("TaskBloom – Smart To-Do List Manager");
        this.taskManager = new TaskManager(new FileStorageService());

        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1240, 780);
        setMinimumSize(new Dimension(980, 640));
        setLocationRelativeTo(null);

        ThemeManager tm = ThemeManager.getInstance();
        tm.addThemeChangeListener(this);

        rootPanel = new JPanel(new BorderLayout());
        sidebar = new Sidebar(this::navigateTo);
        rootPanel.add(sidebar, BorderLayout.WEST);

        mainArea = new JPanel(new BorderLayout(0, 16));
        mainArea.setOpaque(false);
        mainArea.setBorder(new EmptyBorder(18, 24, 18, 24));

        // Top Header
        headerPanel = new JPanel(new BorderLayout(16, 0));
        headerPanel.setOpaque(false);

        JPanel headerLeft = new JPanel();
        headerLeft.setOpaque(false);
        headerLeft.setLayout(new BoxLayout(headerLeft, BoxLayout.Y_AXIS));
        headerTitleLabel = new JLabel("TaskBloom Workspace");
        headerDateLabel = new JLabel(LocalDate.now().format(HEADER_DATE_FMT));
        headerLeft.add(headerTitleLabel);
        headerLeft.add(headerDateLabel);

        JPanel headerRight = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        headerRight.setOpaque(false);

        // Search bar
        searchBox = new RoundedPanel(14);
        searchBox.setLayout(new BorderLayout(8, 0));
        searchBox.setBorder(new EmptyBorder(6, 12, 6, 12));
        searchBox.setPreferredSize(new Dimension(250, 38));

        searchIconLabel = new JLabel();
        searchField = new JTextField();
        searchField.setBorder(BorderFactory.createEmptyBorder());
        searchField.setOpaque(false);
        searchField.setToolTipText("Search tasks by title or description");
        searchField.getDocument().addDocumentListener(new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) { onSearchChanged(); }
            @Override
            public void removeUpdate(DocumentEvent e) { onSearchChanged(); }
            @Override
            public void changedUpdate(DocumentEvent e) { onSearchChanged(); }
        });

        searchBox.add(searchIconLabel, BorderLayout.WEST);
        searchBox.add(searchField, BorderLayout.CENTER);

        addTaskBtn = new RoundedButton("Add Task", IconDrawer.IconType.PLUS,
                tm.getPrimaryPurple(), tm.getPrimaryPurpleHover(), Color.WHITE);
        addTaskBtn.addActionListener(e -> openTaskDialog(null, null));

        themeToggleBtn = new RoundedButton("", IconDrawer.IconType.MOON,
                tm.getCardBackground(), tm.getLightLavender(), tm.getPrimaryPurple());
        themeToggleBtn.setPreferredSize(new Dimension(40, 38));
        themeToggleBtn.setToolTipText("Toggle Light / Dark Mode");
        themeToggleBtn.addActionListener(e -> tm.toggleTheme());

        headerRight.add(searchBox);
        headerRight.add(addTaskBtn);
        headerRight.add(themeToggleBtn);

        headerPanel.add(headerLeft, BorderLayout.WEST);
        headerPanel.add(headerRight, BorderLayout.EAST);
        mainArea.add(headerPanel, BorderLayout.NORTH);

        // Content Pages
        cardLayout = new CardLayout();
        contentCards = new JPanel(cardLayout);
        contentCards.setOpaque(false);

        dashboardPanel = new DashboardPanel(taskManager, this);
        allTasksPanel = new AllTasksPanel(taskManager, this);
        myDayPanel = new MyDayPanel(taskManager, this, () -> openTaskDialog(null, LocalDate.now()));
        upcomingPanel = new UpcomingPanel(taskManager, this);
        completedPanel = new CompletedPanel(taskManager, this);
        categoriesPanel = new CategoriesPanel(taskManager, this);
        settingsPanel = new SettingsPanel(taskManager, this::refreshAllPages);

        contentCards.add(dashboardPanel, Sidebar.NavPage.DASHBOARD.name());
        contentCards.add(allTasksPanel, Sidebar.NavPage.ALL_TASKS.name());
        contentCards.add(myDayPanel, Sidebar.NavPage.MY_DAY.name());
        contentCards.add(upcomingPanel, Sidebar.NavPage.UPCOMING.name());
        contentCards.add(completedPanel, Sidebar.NavPage.COMPLETED.name());
        contentCards.add(categoriesPanel, Sidebar.NavPage.CATEGORIES.name());
        contentCards.add(settingsPanel, Sidebar.NavPage.SETTINGS.name());

        mainArea.add(contentCards, BorderLayout.CENTER);
        rootPanel.add(mainArea, BorderLayout.CENTER);
        setContentPane(rootPanel);

        applyTheme();
        navigateTo(Sidebar.NavPage.DASHBOARD);

        if (taskManager.getLastLoadError() != null) {
            SwingUtilities.invokeLater(() -> {
                JOptionPane.showMessageDialog(this,
                        taskManager.getLastLoadError(),
                        "Data Load Warning",
                        JOptionPane.WARNING_MESSAGE);
                taskManager.clearLastLoadError();
            });
        }
    }

    private void navigateTo(Sidebar.NavPage page) {
        sidebar.setActivePage(page);
        cardLayout.show(contentCards, page.name());
        refreshAllPages();
    }

    private void onSearchChanged() {
        String q = searchField.getText();
        allTasksPanel.setSearchQuery(q);
        if (!q.trim().isEmpty() && sidebar.getActivePage() != Sidebar.NavPage.ALL_TASKS) {
            sidebar.setActivePage(Sidebar.NavPage.ALL_TASKS);
            cardLayout.show(contentCards, Sidebar.NavPage.ALL_TASKS.name());
        }
    }

    private void openTaskDialog(Task existingTask, LocalDate defaultDate) {
        TaskDialog dialog = new TaskDialog(this, existingTask, defaultDate);
        dialog.setVisible(true);
        if (!dialog.isConfirmed()) {
            return;
        }

        try {
            if (existingTask == null) {
                Task newTask = taskManager.createTask(
                        dialog.getTaskTitle(),
                        dialog.getTaskDescription(),
                        dialog.getTaskCategory(),
                        dialog.getTaskDueDate(),
                        dialog.getTaskPriority(),
                        dialog.getTaskStatus()
                );
                taskManager.addTask(newTask);
            } else {
                Task updated = taskManager.createTask(
                        existingTask.getId(),
                        existingTask.getCreatedDate(),
                        dialog.getTaskTitle(),
                        dialog.getTaskDescription(),
                        dialog.getTaskCategory(),
                        dialog.getTaskDueDate(),
                        dialog.getTaskPriority(),
                        dialog.getTaskStatus()
                );
                taskManager.updateTask(updated);
            }
            refreshAllPages();
        } catch (StorageException ex) {
            UIUtils.showStorageError(this, ex);
        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Invalid Input", JOptionPane.WARNING_MESSAGE);
        }
    }

    private void refreshAllPages() {
        dashboardPanel.refreshData();
        allTasksPanel.refreshData();
        myDayPanel.refreshData();
        upcomingPanel.refreshData();
        completedPanel.refreshData();
        categoriesPanel.refreshData();
    }

    // --- TaskCard.TaskActionListener ---

    @Override
    public void onToggleComplete(Task task) {
        try {
            taskManager.toggleComplete(task);
            refreshAllPages();
        } catch (StorageException ex) {
            UIUtils.showStorageError(this, ex);
        }
    }

    @Override
    public void onEdit(Task task) {
        openTaskDialog(task, null);
    }

    @Override
    public void onDelete(Task task) {
        if (UIUtils.confirmDeleteTask(this, task)) {
            try {
                taskManager.deleteTask(task.getId());
                refreshAllPages();
            } catch (StorageException ex) {
                UIUtils.showStorageError(this, ex);
            }
        }
    }

    @Override
    public void onViewDetails(Task task) {
        UIUtils.showTaskDetailsDialog(this, task);
    }

    // --- ThemeManager.ThemeChangeListener ---

    @Override
    public void onThemeChanged() {
        applyTheme();
    }

    private void applyTheme() {
        ThemeManager tm = ThemeManager.getInstance();
        rootPanel.setBackground(tm.getMainBackground());

        headerTitleLabel.setFont(tm.getSemiBoldFont(15));
        headerTitleLabel.setForeground(tm.getMainText());
        headerDateLabel.setFont(tm.getBodyFont(12.5f));
        headerDateLabel.setForeground(tm.getSecondaryText());

        searchBox.setBackground(tm.getCardBackground());
        searchBox.setBorderColor(tm.getBorderColor());
        searchIconLabel.setIcon(IconDrawer.createIcon(IconDrawer.IconType.SEARCH, 16, tm.getSecondaryText()));
        searchField.setFont(tm.getBodyFont(13));
        searchField.setForeground(tm.getMainText());
        searchField.setCaretColor(tm.getMainText());

        addTaskBtn.setColors(tm.getPrimaryPurple(), tm.getPrimaryPurpleHover(), Color.WHITE);
        themeToggleBtn.setIconType(tm.isDarkMode() ? IconDrawer.IconType.SUN : IconDrawer.IconType.MOON);
        themeToggleBtn.setColors(tm.getCardBackground(), tm.getLightLavender(), tm.getPrimaryPurple());
        themeToggleBtn.setBorderColor(tm.getBorderColor());

        sidebar.applyTheme();
        dashboardPanel.applyTheme();
        allTasksPanel.applyTheme();
        myDayPanel.applyTheme();
        upcomingPanel.applyTheme();
        completedPanel.applyTheme();
        categoriesPanel.applyTheme();
        settingsPanel.applyTheme();

        repaint();
    }
}
