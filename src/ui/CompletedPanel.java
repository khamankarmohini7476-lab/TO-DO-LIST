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
 * Completed page: shows all completed tasks with Restore to Pending, View Details, and Delete actions.
 */
public class CompletedPanel extends JPanel {
    private final TaskManager taskManager;
    private final TaskCard.TaskActionListener actionListener;

    private final JLabel titleLabel;
    private final JLabel totalLabel;
    private final JPanel listPanel;

    public CompletedPanel(TaskManager taskManager, TaskCard.TaskActionListener actionListener) {
        this.taskManager = taskManager;
        this.actionListener = actionListener;

        setLayout(new BorderLayout(0, 16));
        setOpaque(false);

        JPanel top = new JPanel();
        top.setOpaque(false);
        top.setLayout(new BoxLayout(top, BoxLayout.Y_AXIS));
        titleLabel = new JLabel("Completed Tasks");
        totalLabel = new JLabel("0 tasks completed");
        top.add(titleLabel);
        top.add(totalLabel);
        add(top, BorderLayout.NORTH);

        listPanel = new JPanel();
        listPanel.setOpaque(false);
        listPanel.setLayout(new BoxLayout(listPanel, BoxLayout.Y_AXIS));
        listPanel.setBorder(new EmptyBorder(4, 2, 20, 2));

        add(UIUtils.createCleanScrollPane(listPanel), BorderLayout.CENTER);
        applyTheme();
        refreshData();
    }

    public void refreshData() {
        List<Task> completed = taskManager.getCompletedTasks();
        totalLabel.setText("Total completed tasks: " + completed.size());

        UIUtils.populateTaskList(listPanel, completed, actionListener, true,
                "No completed tasks yet",
                "Complete a task from Dashboard or All Tasks and it will appear here.",
                IconDrawer.IconType.COMPLETED);
    }

    public void applyTheme() {
        ThemeManager tm = ThemeManager.getInstance();
        titleLabel.setFont(tm.getHeadingFont(22));
        titleLabel.setForeground(tm.getMainText());
        totalLabel.setFont(tm.getBodyFont(13));
        totalLabel.setForeground(tm.getSecondaryText());
        refreshData();
    }
}
