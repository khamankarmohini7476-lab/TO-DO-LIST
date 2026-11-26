package components;

import model.Task;
import model.TaskPriority;
import model.TaskStatus;
import theme.ThemeManager;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.geom.RoundRectangle2D;
import java.time.format.DateTimeFormatter;

/**
 * Reusable rounded card representing a single Task.
 * Visually distinguishes completed and overdue tasks and provides quick action buttons.
 */
public class TaskCard extends RoundedPanel {
    private static final DateTimeFormatter DATE_FMT = DateTimeFormatter.ofPattern("MMM dd, yyyy");

    public interface TaskActionListener {
        void onToggleComplete(Task task);
        void onEdit(Task task);
        void onDelete(Task task);
        void onViewDetails(Task task);
    }

    private final Task task;
    private final TaskActionListener listener;
    private final boolean restoreMode;

    private final CheckToggle checkToggle;
    private final JLabel titleLabel;
    private final JLabel descLabel;
    private final JLabel metaLabel;
    private final JLabel badgeLabel;

    public TaskCard(Task task, TaskActionListener listener) {
        this(task, listener, false);
    }

    public TaskCard(Task task, TaskActionListener listener, boolean restoreMode) {
        super(16);
        this.task = task;
        this.listener = listener;
        this.restoreMode = restoreMode;

        setLayout(new BorderLayout(14, 0));
        setBorder(new EmptyBorder(14, 16, 14, 16));
        setMaximumSize(new Dimension(Integer.MAX_VALUE, 118));

        // Left: Custom completion toggle
        checkToggle = new CheckToggle(task.isCompleted(), () -> {
            if (listener != null) {
                listener.onToggleComplete(task);
            }
        });
        JPanel leftWrap = new JPanel(new GridBagLayout());
        leftWrap.setOpaque(false);
        leftWrap.add(checkToggle);
        add(leftWrap, BorderLayout.WEST);

        // Center: Title, description, and metadata pills
        JPanel center = new JPanel();
        center.setOpaque(false);
        center.setLayout(new BoxLayout(center, BoxLayout.Y_AXIS));

        titleLabel = new JLabel();
        descLabel = new JLabel();
        metaLabel = new JLabel();
        badgeLabel = new JLabel();

        JPanel titleRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        titleRow.setOpaque(false);
        titleRow.setAlignmentX(Component.LEFT_ALIGNMENT);
        titleRow.add(titleLabel);
        titleRow.add(badgeLabel);

        descLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        metaLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        center.add(titleRow);
        center.add(Box.createVerticalStrut(4));
        center.add(descLabel);
        center.add(Box.createVerticalStrut(6));
        center.add(metaLabel);

        add(center, BorderLayout.CENTER);

        // Right: Action buttons
        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 6, 0));
        actions.setOpaque(false);
        ThemeManager tm = ThemeManager.getInstance();

        RoundedButton detailsBtn = new RoundedButton("", IconDrawer.IconType.DETAILS,
                tm.getSurfaceMuted(), tm.getLightLavender(), tm.getPrimaryPurple());
        detailsBtn.setToolTipText("View Task Details");
        detailsBtn.setPreferredSize(new Dimension(34, 34));
        detailsBtn.addActionListener(e -> {
            if (listener != null) listener.onViewDetails(task);
        });

        if (restoreMode) {
            RoundedButton restoreBtn = new RoundedButton("Restore", IconDrawer.IconType.RESTORE,
                    tm.getLightBlue(), tm.getLightLavender(), tm.getMainText());
            restoreBtn.setPreferredSize(new Dimension(100, 34));
            restoreBtn.addActionListener(e -> {
                if (listener != null) listener.onToggleComplete(task);
            });
            actions.add(detailsBtn);
            actions.add(restoreBtn);
        } else {
            RoundedButton editBtn = new RoundedButton("", IconDrawer.IconType.EDIT,
                    tm.getSurfaceMuted(), tm.getLightLavender(), tm.getPrimaryPurple());
            editBtn.setToolTipText("Edit Task");
            editBtn.setPreferredSize(new Dimension(34, 34));
            editBtn.addActionListener(e -> {
                if (listener != null) listener.onEdit(task);
            });
            actions.add(detailsBtn);
            actions.add(editBtn);
        }

        RoundedButton deleteBtn = new RoundedButton("", IconDrawer.IconType.DELETE,
                tm.getSoftPink(), new Color(0xF3C5DA), tm.getDangerText());
        deleteBtn.setToolTipText("Delete Task");
        deleteBtn.setPreferredSize(new Dimension(34, 34));
        deleteBtn.addActionListener(e -> {
            if (listener != null) listener.onDelete(task);
        });
        actions.add(deleteBtn);

        JPanel rightWrap = new JPanel(new GridBagLayout());
        rightWrap.setOpaque(false);
        rightWrap.add(actions);
        add(rightWrap, BorderLayout.EAST);

        populateContent();
    }

    private void populateContent() {
        ThemeManager tm = ThemeManager.getInstance();

        if (task.isOverdue()) {
            setBackground(tm.isDarkMode() ? new Color(0x31202B) : new Color(0xFFF6F9));
            setBorderColor(tm.getDangerText());
        } else if (task.isCompleted()) {
            setBackground(tm.isDarkMode() ? new Color(0x1F2C28) : new Color(0xF8FCFA));
            setBorderColor(tm.getBorderColor());
        } else {
            setBackground(tm.getCardBackground());
            setBorderColor(tm.getBorderColor());
        }

        // Title with strikethrough if completed
        String safeTitle = escapeHtml(task.getTitle());
        if (task.isCompleted()) {
            titleLabel.setText("<html><strike>" + safeTitle + "</strike></html>");
            titleLabel.setForeground(tm.getSecondaryText());
        } else {
            titleLabel.setText(task.getTitle());
            titleLabel.setForeground(tm.getMainText());
        }
        titleLabel.setFont(tm.getSemiBoldFont(14.5f));

        // Polymorphic badge
        badgeLabel.setText("[" + task.getTaskTypeLabel() + "]");
        badgeLabel.setFont(tm.getBodyFont(11));
        badgeLabel.setForeground(tm.getPrimaryPurple());

        // Description
        String desc = task.getDescription().isEmpty()
                ? task.getSummaryBadge()
                : task.getDescription();
        if (desc.length() > 88) {
            desc = desc.substring(0, 85) + "...";
        }
        descLabel.setText(desc);
        descLabel.setFont(tm.getBodyFont(12.5f));
        descLabel.setForeground(tm.getSecondaryText());

        // Metadata line
        String dueText = task.getDueDate().format(DATE_FMT);
        if (task.isOverdue()) {
            dueText += " (Overdue)";
        } else if (task.isDueToday() && !task.isCompleted()) {
            dueText += " (Today)";
        }

        String priorityColor = getPriorityHex(task.getPriority(), tm);
        String statusColor = getStatusHex(task.getStatus(), tm);
        String dueColor = task.isOverdue() ? toHex(tm.getDangerText()) : toHex(tm.getSecondaryText());

        metaLabel.setText("<html>"
                + "<span style='color:" + toHex(tm.getPrimaryPurple()) + ";'><b>" + escapeHtml(task.getCategory()) + "</b></span>"
                + "  &nbsp;•&nbsp;  "
                + "<span style='color:" + dueColor + ";'>Due: " + escapeHtml(dueText) + "</span>"
                + "  &nbsp;•&nbsp;  "
                + "<span style='color:" + priorityColor + ";'>Priority: " + task.getPriority().getLabel() + "</span>"
                + "  &nbsp;•&nbsp;  "
                + "<span style='color:" + statusColor + ";'>" + task.getStatus().getLabel() + "</span>"
                + "</html>");
        metaLabel.setFont(tm.getBodyFont(12));
    }

    private String getPriorityHex(TaskPriority p, ThemeManager tm) {
        switch (p) {
            case HIGH:
                return toHex(tm.getDangerText());
            case MEDIUM:
                return toHex(tm.getWarningText());
            default:
                return toHex(tm.getSuccessText());
        }
    }

    private String getStatusHex(TaskStatus s, ThemeManager tm) {
        switch (s) {
            case COMPLETED:
                return toHex(tm.getSuccessText());
            case IN_PROGRESS:
                return toHex(tm.getPrimaryPurple());
            default:
                return toHex(tm.getSecondaryText());
        }
    }

    private static String toHex(Color c) {
        return String.format("#%02x%02x%02x", c.getRed(), c.getGreen(), c.getBlue());
    }

    private static String escapeHtml(String s) {
        return s.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;");
    }

    private static class CheckToggle extends JComponent {
        private final boolean checked;

        CheckToggle(boolean checked, Runnable onClick) {
            this.checked = checked;
            setPreferredSize(new Dimension(24, 24));
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            setToolTipText(checked ? "Mark as Pending" : "Mark as Completed");
            addMouseListener(new java.awt.event.MouseAdapter() {
                @Override
                public void mouseClicked(java.awt.event.MouseEvent e) {
                    onClick.run();
                }
            });
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            ThemeManager tm = ThemeManager.getInstance();

            int s = 22;
            if (checked) {
                g2.setColor(tm.getPrimaryPurple());
                g2.fill(new RoundRectangle2D.Double(1, 1, s, s, 8, 8));
                IconDrawer.drawIcon(g2, IconDrawer.IconType.CHECK, 24, Color.WHITE);
            } else {
                g2.setColor(tm.getInputBackground());
                g2.fill(new RoundRectangle2D.Double(1, 1, s, s, 8, 8));
                g2.setColor(tm.getPrimaryPurple());
                g2.setStroke(new BasicStroke(1.6f));
                g2.draw(new RoundRectangle2D.Double(1, 1, s, s, 8, 8));
            }
            g2.dispose();
        }
    }
}
