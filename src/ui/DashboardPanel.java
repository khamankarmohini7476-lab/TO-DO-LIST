package ui;

import components.*;
import model.Task;
import service.TaskManager;
import theme.ThemeManager;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.util.List;

/**
 * Dashboard page featuring welcome banner, 4 pastel stat cards,
 * completion progress bar, Today's Tasks, and Upcoming Deadlines.
 */
public class DashboardPanel extends JPanel {
    private final TaskManager taskManager;
    private final TaskCard.TaskActionListener actionListener;

    private final JLabel welcomeTitle;
    private final JLabel welcomeSub;
    private final StatCard totalCard;
    private final StatCard completedCard;
    private final StatCard pendingCard;
    private final StatCard overdueCard;
    private final ProgressPanel progressPanel;

    private final JLabel todayHeader;
    private final JLabel upcomingHeader;
    private final JPanel todayListPanel;
    private final JPanel upcomingListPanel;
    private final RoundedPanel todayContainer;
    private final RoundedPanel upcomingContainer;

    public DashboardPanel(TaskManager taskManager, TaskCard.TaskActionListener actionListener) {
        this.taskManager = taskManager;
        this.actionListener = actionListener;

        setLayout(new BorderLayout(0, 18));
        setOpaque(false);

        JPanel content = new JPanel();
        content.setOpaque(false);
        content.setLayout(new BoxLayout(content, BoxLayout.Y_AXIS));
        content.setBorder(new EmptyBorder(4, 4, 20, 4));

        // A. Welcome Section
        JPanel welcomeBox = new JPanel();
        welcomeBox.setOpaque(false);
        welcomeBox.setLayout(new BoxLayout(welcomeBox, BoxLayout.Y_AXIS));
        welcomeBox.setAlignmentX(Component.LEFT_ALIGNMENT);

        welcomeTitle = new JLabel("Welcome back!");
        welcomeSub = new JLabel("Let's make today productive.");
        welcomeBox.add(welcomeTitle);
        welcomeBox.add(Box.createVerticalStrut(4));
        welcomeBox.add(welcomeSub);

        content.add(welcomeBox);
        content.add(Box.createVerticalStrut(18));

        // B. Statistics Cards
        JPanel statsGrid = new JPanel(new GridLayout(1, 4, 14, 14));
        statsGrid.setOpaque(false);
        statsGrid.setAlignmentX(Component.LEFT_ALIGNMENT);
        statsGrid.setMaximumSize(new Dimension(Integer.MAX_VALUE, 118));

        totalCard = new StatCard("Total Tasks", StatCard.AccentType.LAVENDER, IconDrawer.IconType.ALL_TASKS);
        completedCard = new StatCard("Completed", StatCard.AccentType.MINT, IconDrawer.IconType.COMPLETED);
        pendingCard = new StatCard("Pending", StatCard.AccentType.BLUE, IconDrawer.IconType.MY_DAY);
        overdueCard = new StatCard("Overdue", StatCard.AccentType.PINK, IconDrawer.IconType.UPCOMING);

        statsGrid.add(totalCard);
        statsGrid.add(completedCard);
        statsGrid.add(pendingCard);
        statsGrid.add(overdueCard);

        content.add(statsGrid);
        content.add(Box.createVerticalStrut(16));

        // C. Progress Section
        progressPanel = new ProgressPanel("Overall Completion Progress");
        progressPanel.setAlignmentX(Component.LEFT_ALIGNMENT);
        progressPanel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 118));
        content.add(progressPanel);
        content.add(Box.createVerticalStrut(18));

        // D & E. Today's Tasks & Upcoming Deadlines side by side
        JPanel columns = new JPanel(new GridLayout(1, 2, 16, 0));
        columns.setOpaque(false);
        columns.setAlignmentX(Component.LEFT_ALIGNMENT);

        todayContainer = new RoundedPanel(18);
        todayContainer.setLayout(new BorderLayout(0, 12));
        todayContainer.setBorder(new EmptyBorder(18, 18, 18, 18));
        todayHeader = new JLabel("Today's Tasks");
        todayListPanel = new JPanel();
        todayListPanel.setOpaque(false);
        todayListPanel.setLayout(new BoxLayout(todayListPanel, BoxLayout.Y_AXIS));
        todayContainer.add(todayHeader, BorderLayout.NORTH);
        todayContainer.add(todayListPanel, BorderLayout.CENTER);

        upcomingContainer = new RoundedPanel(18);
        upcomingContainer.setLayout(new BorderLayout(0, 12));
        upcomingContainer.setBorder(new EmptyBorder(18, 18, 18, 18));
        upcomingHeader = new JLabel("Upcoming Deadlines");
        upcomingListPanel = new JPanel();
        upcomingListPanel.setOpaque(false);
        upcomingListPanel.setLayout(new BoxLayout(upcomingListPanel, BoxLayout.Y_AXIS));
        upcomingContainer.add(upcomingHeader, BorderLayout.NORTH);
        upcomingContainer.add(upcomingListPanel, BorderLayout.CENTER);

        columns.add(todayContainer);
        columns.add(upcomingContainer);
        content.add(columns);

        add(UIUtils.createCleanScrollPane(content), BorderLayout.CENTER);
        applyTheme();
        refreshData();
    }

    public void refreshData() {
        totalCard.setValue(taskManager.getTotalCount());
        completedCard.setValue(taskManager.getCompletedCount());
        pendingCard.setValue(taskManager.getPendingCount());
        overdueCard.setValue(taskManager.getOverdueCount());

        progressPanel.updateProgress(taskManager.getCompletedCount(), taskManager.getPendingCount());

        List<Task> todays = taskManager.getTodaysTasks();
        UIUtils.populateTaskList(todayListPanel, todays, actionListener, false,
                "No tasks due today", "Enjoy a calm schedule or add a task for today.",
                IconDrawer.IconType.MY_DAY);

        List<Task> upcoming = taskManager.getUpcomingDeadlines(5);
        UIUtils.populateTaskList(upcomingListPanel, upcoming, actionListener, false,
                "No upcoming deadlines", "You're all caught up on future tasks.",
                IconDrawer.IconType.UPCOMING);
    }

    public void applyTheme() {
        ThemeManager tm = ThemeManager.getInstance();
        welcomeTitle.setFont(tm.getHeadingFont(24));
        welcomeTitle.setForeground(tm.getMainText());
        welcomeSub.setFont(tm.getBodyFont(14));
        welcomeSub.setForeground(tm.getSecondaryText());

        totalCard.applyTheme();
        completedCard.applyTheme();
        pendingCard.applyTheme();
        overdueCard.applyTheme();
        progressPanel.applyTheme();

        todayContainer.setBackground(tm.getCardBackground());
        todayContainer.setBorderColor(tm.getBorderColor());
        todayHeader.setFont(tm.getSemiBoldFont(16));
        todayHeader.setForeground(tm.getMainText());

        upcomingContainer.setBackground(tm.getCardBackground());
        upcomingContainer.setBorderColor(tm.getBorderColor());
        upcomingHeader.setFont(tm.getSemiBoldFont(16));
        upcomingHeader.setForeground(tm.getMainText());

        refreshData();
    }
}
