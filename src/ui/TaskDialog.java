package ui;

import components.RoundedButton;
import model.Task;
import model.TaskPriority;
import model.TaskStatus;
import theme.ThemeManager;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;

/**
 * Modal dialog for creating or editing a Task with full input validation.
 */
public class TaskDialog extends JDialog {
    private final JTextField titleField;
    private final JTextArea descArea;
    private final JComboBox<String> categoryBox;
    private final JTextField dueDateField;
    private final JComboBox<TaskPriority> priorityBox;
    private final JComboBox<TaskStatus> statusBox;

    private boolean confirmed = false;

    public TaskDialog(Frame owner, Task existingTask, LocalDate defaultDueDate) {
        super(owner, existingTask == null ? "Create New Task" : "Edit Task", true);
        ThemeManager tm = ThemeManager.getInstance();

        setSize(470, 540);
        setLocationRelativeTo(owner);
        setResizable(false);

        JPanel root = new JPanel(new BorderLayout(0, 16));
        root.setBackground(tm.getMainBackground());
        root.setBorder(new EmptyBorder(22, 24, 22, 24));

        // Header
        JLabel header = new JLabel(existingTask == null ? "Add a New Task" : "Update Task Details");
        header.setFont(tm.getHeadingFont(20));
        header.setForeground(tm.getMainText());
        root.add(header, BorderLayout.NORTH);

        // Form
        JPanel form = new JPanel();
        form.setOpaque(false);
        form.setLayout(new BoxLayout(form, BoxLayout.Y_AXIS));

        titleField = createTextField(tm);
        descArea = new JTextArea(4, 20);
        descArea.setLineWrap(true);
        descArea.setWrapStyleWord(true);
        descArea.setFont(tm.getBodyFont(13));
        descArea.setBackground(tm.getCardBackground());
        descArea.setForeground(tm.getMainText());
        descArea.setCaretColor(tm.getMainText());
        descArea.setBorder(new EmptyBorder(8, 10, 8, 10));

        categoryBox = new JComboBox<>(Task.DEFAULT_CATEGORIES);
        UIUtils.styleComboBox(categoryBox);

        dueDateField = createTextField(tm);
        LocalDate initialDate = existingTask != null
                ? existingTask.getDueDate()
                : (defaultDueDate != null ? defaultDueDate : LocalDate.now());
        dueDateField.setText(initialDate.toString());

        priorityBox = new JComboBox<>(TaskPriority.values());
        UIUtils.styleComboBox(priorityBox);

        statusBox = new JComboBox<>(TaskStatus.values());
        UIUtils.styleComboBox(statusBox);

        if (existingTask != null) {
            titleField.setText(existingTask.getTitle());
            descArea.setText(existingTask.getDescription());
            categoryBox.setSelectedItem(existingTask.getCategory());
            priorityBox.setSelectedItem(existingTask.getPriority());
            statusBox.setSelectedItem(existingTask.getStatus());
        } else {
            priorityBox.setSelectedItem(TaskPriority.MEDIUM);
            statusBox.setSelectedItem(TaskStatus.PENDING);
        }

        addField(form, "Task Title *", titleField, tm);
        JScrollPane descScroll = new JScrollPane(descArea);
        descScroll.setBorder(BorderFactory.createLineBorder(tm.getBorderColor(), 1, true));
        addField(form, "Description", descScroll, tm);

        JPanel rowTwo = new JPanel(new GridLayout(1, 2, 12, 0));
        rowTwo.setOpaque(false);
        rowTwo.setMaximumSize(new Dimension(Integer.MAX_VALUE, 64));
        rowTwo.add(wrapField("Category *", categoryBox, tm));
        rowTwo.add(wrapField("Due Date (YYYY-MM-DD) *", dueDateField, tm));
        form.add(rowTwo);
        form.add(Box.createVerticalStrut(12));

        JPanel rowThree = new JPanel(new GridLayout(1, 2, 12, 0));
        rowThree.setOpaque(false);
        rowThree.setMaximumSize(new Dimension(Integer.MAX_VALUE, 64));
        rowThree.add(wrapField("Priority *", priorityBox, tm));
        rowThree.add(wrapField("Status *", statusBox, tm));
        form.add(rowThree);

        root.add(form, BorderLayout.CENTER);

        // Footer buttons
        JPanel footer = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        footer.setOpaque(false);

        RoundedButton cancelBtn = new RoundedButton("Cancel",
                tm.getSurfaceMuted(), tm.getLightLavender(), tm.getMainText());
        cancelBtn.addActionListener(e -> dispose());

        RoundedButton saveBtn = new RoundedButton(
                existingTask == null ? "Create Task" : "Save Changes",
                tm.getPrimaryPurple(), tm.getPrimaryPurpleHover(), Color.WHITE);
        saveBtn.addActionListener(e -> onSave());

        footer.add(cancelBtn);
        footer.add(saveBtn);
        root.add(footer, BorderLayout.SOUTH);

        setContentPane(root);
    }

    private JTextField createTextField(ThemeManager tm) {
        JTextField tf = new JTextField();
        tf.setFont(tm.getBodyFont(13));
        tf.setBackground(tm.getCardBackground());
        tf.setForeground(tm.getMainText());
        tf.setCaretColor(tm.getMainText());
        tf.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(tm.getBorderColor(), 1, true),
                new EmptyBorder(7, 10, 7, 10)
        ));
        return tf;
    }

    private void addField(JPanel form, String label, JComponent comp, ThemeManager tm) {
        JLabel lbl = new JLabel(label);
        lbl.setFont(tm.getSemiBoldFont(12.5f));
        lbl.setForeground(tm.getMainText());
        lbl.setAlignmentX(Component.LEFT_ALIGNMENT);

        comp.setAlignmentX(Component.LEFT_ALIGNMENT);
        if (!(comp instanceof JScrollPane)) {
            comp.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));
        } else {
            comp.setMaximumSize(new Dimension(Integer.MAX_VALUE, 96));
        }

        form.add(lbl);
        form.add(Box.createVerticalStrut(5));
        form.add(comp);
        form.add(Box.createVerticalStrut(12));
    }

    private JPanel wrapField(String label, JComponent comp, ThemeManager tm) {
        JPanel p = new JPanel(new BorderLayout(0, 5));
        p.setOpaque(false);
        JLabel lbl = new JLabel(label);
        lbl.setFont(tm.getSemiBoldFont(12.5f));
        lbl.setForeground(tm.getMainText());
        p.add(lbl, BorderLayout.NORTH);
        p.add(comp, BorderLayout.CENTER);
        return p;
    }

    private void onSave() {
        String title = titleField.getText().trim();
        if (title.isEmpty()) {
            showValidationError("Task title cannot be empty.");
            titleField.requestFocus();
            return;
        }

        if (categoryBox.getSelectedItem() == null) {
            showValidationError("Please select a category.");
            return;
        }

        String dateStr = dueDateField.getText().trim();
        try {
            LocalDate.parse(dateStr);
        } catch (DateTimeParseException ex) {
            showValidationError("Please enter a valid due date in YYYY-MM-DD format (e.g., 2026-11-30).");
            dueDateField.requestFocus();
            return;
        }

        if (priorityBox.getSelectedItem() == null) {
            showValidationError("Please select a priority.");
            return;
        }

        if (statusBox.getSelectedItem() == null) {
            showValidationError("Please select a status.");
            return;
        }

        confirmed = true;
        dispose();
    }

    private void showValidationError(String msg) {
        JOptionPane.showMessageDialog(this, msg, "Validation Error", JOptionPane.WARNING_MESSAGE);
    }

    public boolean isConfirmed() {
        return confirmed;
    }

    public String getTaskTitle() {
        return titleField.getText().trim();
    }

    public String getTaskDescription() {
        return descArea.getText().trim();
    }

    public String getTaskCategory() {
        return (String) categoryBox.getSelectedItem();
    }

    public LocalDate getTaskDueDate() {
        return LocalDate.parse(dueDateField.getText().trim());
    }

    public TaskPriority getTaskPriority() {
        return (TaskPriority) priorityBox.getSelectedItem();
    }

    public TaskStatus getTaskStatus() {
        return (TaskStatus) statusBox.getSelectedItem();
    }
}
