package ui;

import components.IconDrawer;
import components.TaskCard;
import model.Task;
import service.TaskManager;
import theme.ThemeManager;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.util.List;

/**
 * Displays all tasks with search, status/priority filter, category filter, and sorting.
 */
public class AllTasksPanel extends JPanel {
    private final TaskManager taskManager;
    private final TaskCard.TaskActionListener actionListener;

    private final JLabel headerTitle;
    private final JLabel countLabel;
    private final JComboBox<TaskManager.FilterType> filterCombo;
    private final JComboBox<String> categoryCombo;
    private final JComboBox<TaskManager.SortType> sortCombo;
    private final JPanel listPanel;

    private String currentSearchQuery = "";

    public AllTasksPanel(TaskManager taskManager, TaskCard.TaskActionListener actionListener) {
        this.taskManager = taskManager;
        this.actionListener = actionListener;

        setLayout(new BorderLayout(0, 16));
        setOpaque(false);

        JPanel topBar = new JPanel(new BorderLayout(12, 10));
        topBar.setOpaque(false);

        JPanel titleWrap = new JPanel();
        titleWrap.setOpaque(false);
        titleWrap.setLayout(new BoxLayout(titleWrap, BoxLayout.Y_AXIS));
        headerTitle = new JLabel("All Tasks");
        countLabel = new JLabel("0 tasks shown");
        titleWrap.add(headerTitle);
        titleWrap.add(countLabel);

        JPanel controls = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        controls.setOpaque(false);

        filterCombo = new JComboBox<>(TaskManager.FilterType.values());
        filterCombo.addActionListener(e -> refreshData());

        String[] cats = new String[Task.DEFAULT_CATEGORIES.length + 1];
        cats[0] = "All";
        System.arraycopy(Task.DEFAULT_CATEGORIES, 0, cats, 1, Task.DEFAULT_CATEGORIES.length);
        categoryCombo = new JComboBox<>(cats);
        categoryCombo.addActionListener(e -> refreshData());

        sortCombo = new JComboBox<>(TaskManager.SortType.values());
        sortCombo.addActionListener(e -> refreshData());

        controls.add(new JLabel("Filter:"));
        controls.add(filterCombo);
        controls.add(new JLabel("Category:"));
        controls.add(categoryCombo);
        controls.add(new JLabel("Sort:"));
        controls.add(sortCombo);

        topBar.add(titleWrap, BorderLayout.WEST);
        topBar.add(controls, BorderLayout.EAST);
        add(topBar, BorderLayout.NORTH);

        listPanel = new JPanel();
        listPanel.setOpaque(false);
        listPanel.setLayout(new BoxLayout(listPanel, BoxLayout.Y_AXIS));
        listPanel.setBorder(new EmptyBorder(4, 2, 20, 2));

        add(UIUtils.createCleanScrollPane(listPanel), BorderLayout.CENTER);

        applyTheme();
        refreshData();
    }

    public void setSearchQuery(String query) {
        this.currentSearchQuery = query == null ? "" : query;
        refreshData();
    }

    public void refreshData() {
        TaskManager.FilterType filter = (TaskManager.FilterType) filterCombo.getSelectedItem();
        String category = (String) categoryCombo.getSelectedItem();
        TaskManager.SortType sort = (TaskManager.SortType) sortCombo.getSelectedItem();

        List<Task> filtered = taskManager.filterTasks(currentSearchQuery, filter, category, sort);
        countLabel.setText(filtered.size() + (filtered.size() == 1 ? " task" : " tasks") + " shown");

        UIUtils.populateTaskList(listPanel, filtered, actionListener, false,
                "No matching tasks found",
                "Try adjusting your search query or filters, or add a new task.",
                IconDrawer.IconType.ALL_TASKS);
    }

    public void applyTheme() {
        ThemeManager tm = ThemeManager.getInstance();
        headerTitle.setFont(tm.getHeadingFont(22));
        headerTitle.setForeground(tm.getMainText());
        countLabel.setFont(tm.getBodyFont(13));
        countLabel.setForeground(tm.getSecondaryText());

        UIUtils.styleComboBox(filterCombo);
        UIUtils.styleComboBox(categoryCombo);
        UIUtils.styleComboBox(sortCombo);
        refreshData();
    }
}
