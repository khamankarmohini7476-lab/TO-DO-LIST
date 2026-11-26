package ui;

import components.IconDrawer;
import components.RoundedPanel;
import components.TaskCard;
import model.Task;
import service.StorageException;
import service.TaskManager;
import theme.ThemeManager;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.time.format.DateTimeFormatter;
import java.util.List;

/**
 * Shared UI utilities for TaskBloom pages:
 * - Consistent empty states
 * - Styled scroll panes
 * - Task details & delete confirmation dialogs
 */
public class UIUtils {
    private static final DateTimeFormatter DATE_FMT = DateTimeFormatter.ofPattern("MMMM dd, yyyy");
    private static final DateTimeFormatter DT_FMT = DateTimeFormatter.ofPattern("MMM dd, yyyy 'at' hh:mm a");

    public static JScrollPane createCleanScrollPane(JComponent view) {
        JScrollPane sp = new JScrollPane(view);
        sp.setBorder(BorderFactory.createEmptyBorder());
        sp.setOpaque(false);
        sp.getViewport().setOpaque(false);
        sp.getVerticalScrollBar().setUnitIncrement(16);
        sp.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        return sp;
    }

    public static JPanel createEmptyState(String title, String subtitle, IconDrawer.IconType iconType) {
        ThemeManager tm = ThemeManager.getInstance();
        RoundedPanel panel = new RoundedPanel(18, tm.getBorderColor());
        panel.setBackground(tm.getCardBackground());
        panel.setLayout(new GridBagLayout());
        panel.setBorder(new EmptyBorder(40, 24, 40, 24));
        panel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 200));

        JPanel inner = new JPanel();
        inner.setOpaque(false);
        inner.setLayout(new BoxLayout(inner, BoxLayout.Y_AXIS));

        JLabel iconLbl = new JLabel(IconDrawer.createIcon(iconType, 40, tm.getPrimaryPurple()));
        iconLbl.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel titleLbl = new JLabel(title);
        titleLbl.setFont(tm.getSemiBoldFont(16));
        titleLbl.setForeground(tm.getMainText());
        titleLbl.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel subLbl = new JLabel(subtitle);
        subLbl.setFont(tm.getBodyFont(13));
        subLbl.setForeground(tm.getSecondaryText());
        subLbl.setAlignmentX(Component.CENTER_ALIGNMENT);

        inner.add(iconLbl);
        inner.add(Box.createVerticalStrut(12));
        inner.add(titleLbl);
        inner.add(Box.createVerticalStrut(4));
        inner.add(subLbl);

        panel.add(inner);
        return panel;
    }

    public static void populateTaskList(JPanel container, List<Task> tasks,
                                        TaskCard.TaskActionListener listener,
                                        boolean restoreMode,
                                        String emptyTitle, String emptySubtitle,
                                        IconDrawer.IconType emptyIcon) {
        container.removeAll();
        if (tasks.isEmpty()) {
            container.add(createEmptyState(emptyTitle, emptySubtitle, emptyIcon));
        } else {
            for (Task t : tasks) {
                container.add(new TaskCard(t, listener, restoreMode));
                container.add(Box.createVerticalStrut(10));
            }
        }
        container.revalidate();
        container.repaint();
    }

    public static void showTaskDetailsDialog(Component parent, Task task) {
        StringBuilder sb = new StringBuilder();
        sb.append("Title: ").append(task.getTitle()).append("\n");
        sb.append("Type: ").append(task.getTaskTypeLabel()).append(" (").append(task.getSummaryBadge()).append(")\n");
        sb.append("Category: ").append(task.getCategory()).append("\n");
        sb.append("Priority: ").append(task.getPriority().getLabel()).append("\n");
        sb.append("Status: ").append(task.getStatus().getLabel());
        if (task.isOverdue()) {
            sb.append(" (OVERDUE)");
        }
        sb.append("\n");
        sb.append("Due Date: ").append(task.getDueDate().format(DATE_FMT)).append("\n");
        sb.append("Created: ").append(task.getCreatedDate().format(DT_FMT)).append("\n");
        if (task.getCompletedDate() != null) {
            sb.append("Completed On: ").append(task.getCompletedDate().format(DATE_FMT)).append("\n");
        }
        sb.append("\nDescription:\n");
        sb.append(task.getDescription().isEmpty() ? "(No description provided)" : task.getDescription());

        JTextArea area = new JTextArea(sb.toString());
        area.setEditable(false);
        area.setLineWrap(true);
        area.setWrapStyleWord(true);
        area.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        area.setRows(10);
        area.setColumns(36);
        area.setBorder(new EmptyBorder(8, 8, 8, 8));

        JOptionPane.showMessageDialog(parent, new JScrollPane(area),
                "Task Details", JOptionPane.INFORMATION_MESSAGE);
    }

    public static boolean confirmDeleteTask(Component parent, Task task) {
        int res = JOptionPane.showConfirmDialog(
                parent,
                "Are you sure you want to delete \"" + task.getTitle() + "\"?\nThis action cannot be undone.",
                "Confirm Delete",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE
        );
        return res == JOptionPane.YES_OPTION;
    }

    public static void showStorageError(Component parent, StorageException ex) {
        JOptionPane.showMessageDialog(
                parent,
                "Storage error: " + ex.getMessage(),
                "Save Error",
                JOptionPane.ERROR_MESSAGE
        );
    }

    public static void styleComboBox(JComboBox<?> combo) {
        ThemeManager tm = ThemeManager.getInstance();
        combo.setFont(tm.getBodyFont(13));
        combo.setBackground(tm.getCardBackground());
        combo.setForeground(tm.getMainText());
        combo.setFocusable(false);
    }
}
