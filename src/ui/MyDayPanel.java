package ui;

import components.*;
import model.Task;
import service.TaskManager;
import theme.ThemeManager;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.util.List;
import java.util.stream.Collectors;

/**
 * My Day page: shows tasks due today, completed today, remaining today,
 * daily progress bar, and a quick button to add a task for today.
 */
public class MyDayPanel extends JPanel {
    private final TaskManager taskManager;
    private final TaskCard.TaskActionListener actionListener;
    private final Runnable onAddTodayTask;

    private final JLabel titleLabel;
    private final JLabel subLabel;
    private final RoundedButton addTodayBtn;
    private final ProgressPanel dailyProgress;
    private final JLabel remainingHeader;
    private final JLabel completedHeader;
    private final JPanel remainingList;
    private final JPanel completedList;

    public MyDayPanel(TaskManager taskManager, TaskCard.TaskActionListener actionListener, Runnable onAddTodayTask) {
        this.taskManager = taskManager;
        this.actionListener = actionListener;
        this.onAddTodayTask = onAddTodayTask;

        setLayout(new BorderLayout(0, 16));
        setOpaque(false);

        JPanel top = new JPanel(new BorderLayout());
        top.setOpaque(false);

        JPanel titleBox = new JPanel();
        titleBox.setOpaque(false);
        titleBox.setLayout(new BoxLayout(titleBox, BoxLayout.Y_AXIS));
        titleLabel = new JLabel("My Day");
        subLabel = new JLabel("Focus on what matters today.");
        titleBox.add(titleLabel);
        titleBox.add(subLabel);

        ThemeManager tm = ThemeManager.getInstance();
        addTodayBtn = new RoundedButton("Add Task for Today", IconDrawer.IconType.PLUS,
                tm.getPrimaryPurple(), tm.getPrimaryPurpleHover(), Color.WHITE);
        addTodayBtn.addActionListener(e -> {
            if (onAddTodayTask != null) onAddTodayTask.run();
        });

        top.add(titleBox, BorderLayout.WEST);
        top.add(addTodayBtn, BorderLayout.EAST);
        add(top, BorderLayout.NORTH);

        JPanel body = new JPanel();
        body.setOpaque(false);
        body.setLayout(new BoxLayout(body, BoxLayout.Y_AXIS));
        body.setBorder(new EmptyBorder(4, 2, 20, 2));

        dailyProgress = new ProgressPanel("Today's Completion Progress");
        dailyProgress.setAlignmentX(Component.LEFT_ALIGNMENT);
        dailyProgress.setMaximumSize(new Dimension(Integer.MAX_VALUE, 118));
        body.add(dailyProgress);
        body.add(Box.createVerticalStrut(18));

        remainingHeader = new JLabel("Remaining Today (0)");
        remainingHeader.setAlignmentX(Component.LEFT_ALIGNMENT);
        body.add(remainingHeader);
        body.add(Box.createVerticalStrut(10));

        remainingList = new JPanel();
        remainingList.setOpaque(false);
        remainingList.setLayout(new BoxLayout(remainingList, BoxLayout.Y_AXIS));
        remainingList.setAlignmentX(Component.LEFT_ALIGNMENT);
        body.add(remainingList);

        body.add(Box.createVerticalStrut(18));
        completedHeader = new JLabel("Completed Today (0)");
        completedHeader.setAlignmentX(Component.LEFT_ALIGNMENT);
        body.add(completedHeader);
        body.add(Box.createVerticalStrut(10));

        completedList = new JPanel();
        completedList.setOpaque(false);
        completedList.setLayout(new BoxLayout(completedList, BoxLayout.Y_AXIS));
        completedList.setAlignmentX(Component.LEFT_ALIGNMENT);
        body.add(completedList);

        add(UIUtils.createCleanScrollPane(body), BorderLayout.CENTER);
        applyTheme();
        refreshData();
    }

    public void refreshData() {
        List<Task> todayTasks = taskManager.getTodaysTasks();
        List<Task> remaining = todayTasks.stream().filter(t -> !t.isCompleted()).collect(Collectors.toList());
        List<Task> completedToday = taskManager.getAllTasks().stream()
                .filter(t -> t.isCompleted() && (t.isDueToday() || t.isCompletedToday()))
                .collect(Collectors.toList());

        dailyProgress.updateProgress(completedToday.size(), remaining.size());
        remainingHeader.setText("Remaining Today (" + remaining.size() + ")");
        completedHeader.setText("Completed Today (" + completedToday.size() + ")");

        UIUtils.populateTaskList(remainingList, remaining, actionListener, false,
                "All clear for today!", "You have no remaining tasks scheduled for today.",
                IconDrawer.IconType.MY_DAY);

        UIUtils.populateTaskList(completedList, completedToday, actionListener, false,
                "No tasks completed yet today", "Check off a task above to track your daily momentum.",
                IconDrawer.IconType.COMPLETED);
    }

    public void applyTheme() {
        ThemeManager tm = ThemeManager.getInstance();
        titleLabel.setFont(tm.getHeadingFont(22));
        titleLabel.setForeground(tm.getMainText());
        subLabel.setFont(tm.getBodyFont(13));
        subLabel.setForeground(tm.getSecondaryText());

        addTodayBtn.setColors(tm.getPrimaryPurple(), tm.getPrimaryPurpleHover(), Color.WHITE);
        dailyProgress.applyTheme();

        remainingHeader.setFont(tm.getSemiBoldFont(15));
        remainingHeader.setForeground(tm.getMainText());
        completedHeader.setFont(tm.getSemiBoldFont(15));
        completedHeader.setForeground(tm.getMainText());
        refreshData();
    }
}
