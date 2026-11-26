package ui;

import components.IconDrawer;
import components.RoundedButton;
import components.TaskCard;
import model.Task;
import service.TaskManager;
import theme.ThemeManager;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Categories page: organizes tasks by Study, Personal, Work, Shopping, and Other.
 */
public class CategoriesPanel extends JPanel {
    private final TaskManager taskManager;
    private final TaskCard.TaskActionListener actionListener;

    private final JLabel titleLabel;
    private final JLabel subLabel;
    private final Map<String, RoundedButton> categoryButtons = new LinkedHashMap<>();
    private final JPanel listPanel;

    private String selectedCategory = "All";

    public CategoriesPanel(TaskManager taskManager, TaskCard.TaskActionListener actionListener) {
        this.taskManager = taskManager;
        this.actionListener = actionListener;

        setLayout(new BorderLayout(0, 16));
        setOpaque(false);

        JPanel top = new JPanel(new BorderLayout(0, 12));
        top.setOpaque(false);

        JPanel titleBox = new JPanel();
        titleBox.setOpaque(false);
        titleBox.setLayout(new BoxLayout(titleBox, BoxLayout.Y_AXIS));
        titleLabel = new JLabel("Categories");
        subLabel = new JLabel("Browse and filter your tasks by category.");
        titleBox.add(titleLabel);
        titleBox.add(subLabel);

        JPanel chipBar = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 4));
        chipBar.setOpaque(false);

        addCategoryChip(chipBar, "All");
        for (String cat : Task.DEFAULT_CATEGORIES) {
            addCategoryChip(chipBar, cat);
        }

        top.add(titleBox, BorderLayout.NORTH);
        top.add(chipBar, BorderLayout.CENTER);
        add(top, BorderLayout.NORTH);

        listPanel = new JPanel();
        listPanel.setOpaque(false);
        listPanel.setLayout(new BoxLayout(listPanel, BoxLayout.Y_AXIS));
        listPanel.setBorder(new EmptyBorder(4, 2, 20, 2));

        add(UIUtils.createCleanScrollPane(listPanel), BorderLayout.CENTER);
        applyTheme();
        refreshData();
    }

    private void addCategoryChip(JPanel chipBar, String category) {
        ThemeManager tm = ThemeManager.getInstance();
        RoundedButton btn = new RoundedButton(category, tm.getCardBackground(), tm.getLightLavender(), tm.getMainText());
        btn.setCornerRadius(16);
        btn.addActionListener(e -> {
            selectedCategory = category;
            updateChipStyles();
            refreshData();
        });
        categoryButtons.put(category, btn);
        chipBar.add(btn);
    }

    private void updateChipStyles() {
        ThemeManager tm = ThemeManager.getInstance();
        for (Map.Entry<String, RoundedButton> entry : categoryButtons.entrySet()) {
            String cat = entry.getKey();
            RoundedButton btn = entry.getValue();
            int count = "All".equals(cat) ? taskManager.getTotalCount() : taskManager.getCategoryCount(cat);
            btn.setText(cat + " (" + count + ")");

            if (cat.equals(selectedCategory)) {
                btn.setColors(tm.getPrimaryPurple(), tm.getPrimaryPurpleHover(), Color.WHITE);
                btn.setBorderColor(null);
            } else {
                btn.setColors(tm.getCardBackground(), tm.getLightLavender(), tm.getMainText());
                btn.setBorderColor(tm.getBorderColor());
            }
        }
    }

    public void refreshData() {
        updateChipStyles();
        List<Task> tasks = taskManager.getTasksByCategory(selectedCategory, "");
        UIUtils.populateTaskList(listPanel, tasks, actionListener, false,
                "No tasks in " + selectedCategory,
                "Create a new task and assign it to " + selectedCategory + ".",
                IconDrawer.IconType.CATEGORIES);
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
