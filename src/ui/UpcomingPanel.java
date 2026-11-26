package ui;

import components.IconDrawer;
import components.RoundedPanel;
import components.TaskCard;
import model.Task;
import service.TaskManager;
import theme.ThemeManager;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Upcoming page: groups tasks into Overdue (highlighted), Today, Tomorrow, Next 7 Days, and Later.
 */
public class UpcomingPanel extends JPanel {
    private final TaskManager taskManager;
    private final TaskCard.TaskActionListener actionListener;

    private final JLabel titleLabel;
    private final JLabel subLabel;
    private final JPanel sectionsPanel;

    public UpcomingPanel(TaskManager taskManager, TaskCard.TaskActionListener actionListener) {
        this.taskManager = taskManager;
        this.actionListener = actionListener;

        setLayout(new BorderLayout(0, 16));
        setOpaque(false);

        JPanel top = new JPanel();
        top.setOpaque(false);
        top.setLayout(new BoxLayout(top, BoxLayout.Y_AXIS));
        titleLabel = new JLabel("Upcoming Schedule");
        subLabel = new JLabel("Tasks grouped by timeline, with overdue items highlighted first.");
        top.add(titleLabel);
        top.add(subLabel);
        add(top, BorderLayout.NORTH);

        sectionsPanel = new JPanel();
        sectionsPanel.setOpaque(false);
        sectionsPanel.setLayout(new BoxLayout(sectionsPanel, BoxLayout.Y_AXIS));
        sectionsPanel.setBorder(new EmptyBorder(4, 2, 20, 2));

        add(UIUtils.createCleanScrollPane(sectionsPanel), BorderLayout.CENTER);
        applyTheme();
        refreshData();
    }

    public void refreshData() {
        sectionsPanel.removeAll();
        ThemeManager tm = ThemeManager.getInstance();

        List<Task> overdue = taskManager.getOverdueTasks();
        List<Task> today = taskManager.getTodaysTasks().stream()
                .filter(t -> !t.isCompleted()).collect(Collectors.toList());
        List<Task> tomorrow = taskManager.getTomorrowTasks();
        List<Task> next7 = taskManager.getNext7DaysTasks();
        List<Task> later = taskManager.getLaterTasks();

        if (!overdue.isEmpty()) {
            sectionsPanel.add(createGroupSection("Overdue Tasks (" + overdue.size() + ")", overdue,
                    tm.getSoftPink(), tm.getDangerText()));
            sectionsPanel.add(Box.createVerticalStrut(16));
        }

        sectionsPanel.add(createGroupSection("Today (" + today.size() + ")", today,
                tm.getCardBackground(), tm.getMainText()));
        sectionsPanel.add(Box.createVerticalStrut(14));

        sectionsPanel.add(createGroupSection("Tomorrow (" + tomorrow.size() + ")", tomorrow,
                tm.getCardBackground(), tm.getMainText()));
        sectionsPanel.add(Box.createVerticalStrut(14));

        sectionsPanel.add(createGroupSection("Next 7 Days (" + next7.size() + ")", next7,
                tm.getCardBackground(), tm.getMainText()));
        sectionsPanel.add(Box.createVerticalStrut(14));

        sectionsPanel.add(createGroupSection("Later (" + later.size() + ")", later,
                tm.getCardBackground(), tm.getMainText()));

        sectionsPanel.revalidate();
        sectionsPanel.repaint();
    }

    private JPanel createGroupSection(String heading, List<Task> tasks, Color bgColor, Color headingColor) {
        ThemeManager tm = ThemeManager.getInstance();
        RoundedPanel section = new RoundedPanel(18, tm.getBorderColor());
        section.setBackground(bgColor);
        section.setLayout(new BorderLayout(0, 10));
        section.setBorder(new EmptyBorder(16, 18, 16, 18));
        section.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel lbl = new JLabel(heading);
        lbl.setFont(tm.getSemiBoldFont(15.5f));
        lbl.setForeground(headingColor);
        section.add(lbl, BorderLayout.NORTH);

        JPanel list = new JPanel();
        list.setOpaque(false);
        list.setLayout(new BoxLayout(list, BoxLayout.Y_AXIS));

        if (tasks.isEmpty()) {
            JLabel empty = new JLabel("No tasks scheduled in this window.");
            empty.setFont(tm.getBodyFont(13));
            empty.setForeground(tm.getSecondaryText());
            list.add(empty);
        } else {
            for (Task t : tasks) {
                list.add(new TaskCard(t, actionListener, false));
                list.add(Box.createVerticalStrut(8));
            }
        }

        section.add(list, BorderLayout.CENTER);
        return section;
    }

    public void applyTheme() {
        ThemeManager tm = ThemeManager.getInstance();
        titleLabel.setFont(tm.getHeadingFont(22));
        titleLabel.setForeground(tm.getMainText());
        subLabel.setFont(tm.getBodyFont(13));
        subLabel.setForeground(tm.getSecondaryText());
        refreshData();
    }
}
