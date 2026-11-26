package ui;

import components.RoundedButton;
import components.RoundedPanel;
import service.StorageException;
import service.TaskManager;
import theme.ThemeManager;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

/**
 * Settings page: theme switching, default theme preference,
 * sample task seeding, clear all data with confirmation, and app info.
 */
public class SettingsPanel extends JPanel {
    private final TaskManager taskManager;
    private final Runnable onDataChanged;

    private final JLabel titleLabel;
    private final JLabel subLabel;
    private final RoundedPanel appearanceCard;
    private final RoundedPanel dataCard;
    private final RoundedPanel aboutCard;

    private final JLabel appearanceTitle;
    private final JLabel defaultThemeLabel;
    private final JComboBox<ThemeManager.ThemeMode> defaultThemeCombo;
    private final RoundedButton lightBtn;
    private final RoundedButton darkBtn;

    private final JLabel dataTitle;
    private final JLabel dataDesc;
    private final RoundedButton sampleBtn;
    private final RoundedButton clearBtn;

    private final JLabel aboutTitle;
    private final JLabel aboutText;

    public SettingsPanel(TaskManager taskManager, Runnable onDataChanged) {
        this.taskManager = taskManager;
        this.onDataChanged = onDataChanged;

        setLayout(new BorderLayout(0, 16));
        setOpaque(false);

        JPanel top = new JPanel();
        top.setOpaque(false);
        top.setLayout(new BoxLayout(top, BoxLayout.Y_AXIS));
        titleLabel = new JLabel("Settings");
        subLabel = new JLabel("Customize appearance, manage local storage, and view application info.");
        top.add(titleLabel);
        top.add(subLabel);
        add(top, BorderLayout.NORTH);

        JPanel body = new JPanel();
        body.setOpaque(false);
        body.setLayout(new BoxLayout(body, BoxLayout.Y_AXIS));
        body.setBorder(new EmptyBorder(4, 2, 20, 2));

        ThemeManager tm = ThemeManager.getInstance();

        // 1. Appearance Card
        appearanceCard = new RoundedPanel(18);
        appearanceCard.setLayout(new BorderLayout(0, 14));
        appearanceCard.setBorder(new EmptyBorder(20, 22, 20, 22));
        appearanceCard.setAlignmentX(Component.LEFT_ALIGNMENT);
        appearanceCard.setMaximumSize(new Dimension(Integer.MAX_VALUE, 190));

        appearanceTitle = new JLabel("Appearance & Theme");
        appearanceCard.add(appearanceTitle, BorderLayout.NORTH);

        JPanel themeControls = new JPanel(new GridLayout(2, 1, 0, 12));
        themeControls.setOpaque(false);

        JPanel modeRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        modeRow.setOpaque(false);
        lightBtn = new RoundedButton("Light Mode", tm.getLightLavender(), tm.getPrimaryPurple(), tm.getMainText());
        darkBtn = new RoundedButton("Dark Mode", tm.getSurfaceMuted(), tm.getPrimaryPurple(), tm.getMainText());
        lightBtn.addActionListener(e -> tm.setThemeMode(ThemeManager.ThemeMode.LIGHT));
        darkBtn.addActionListener(e -> tm.setThemeMode(ThemeManager.ThemeMode.DARK));
        modeRow.add(new JLabel("Active Theme:"));
        modeRow.add(lightBtn);
        modeRow.add(darkBtn);

        JPanel defaultRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        defaultRow.setOpaque(false);
        defaultThemeLabel = new JLabel("Default Startup Theme:");
        defaultThemeCombo = new JComboBox<>(ThemeManager.ThemeMode.values());
        defaultThemeCombo.setSelectedItem(tm.getDefaultMode());
        defaultThemeCombo.addActionListener(e -> {
            ThemeManager.ThemeMode selected = (ThemeManager.ThemeMode) defaultThemeCombo.getSelectedItem();
            tm.setDefaultMode(selected);
        });
        defaultRow.add(defaultThemeLabel);
        defaultRow.add(defaultThemeCombo);

        themeControls.add(modeRow);
        themeControls.add(defaultRow);
        appearanceCard.add(themeControls, BorderLayout.CENTER);

        body.add(appearanceCard);
        body.add(Box.createVerticalStrut(16));

        // 2. Data Management Card
        dataCard = new RoundedPanel(18);
        dataCard.setLayout(new BorderLayout(0, 12));
        dataCard.setBorder(new EmptyBorder(20, 22, 20, 22));
        dataCard.setAlignmentX(Component.LEFT_ALIGNMENT);
        dataCard.setMaximumSize(new Dimension(Integer.MAX_VALUE, 160));

        dataTitle = new JLabel("Local Data Storage");
        dataDesc = new JLabel("All tasks are automatically serialized to data/tasks.dat after every change.");

        JPanel dataActions = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 0));
        dataActions.setOpaque(false);

        sampleBtn = new RoundedButton("Restore Sample Tasks",
                tm.getLightBlue(), tm.getLightLavender(), tm.getMainText());
        sampleBtn.addActionListener(e -> {
            int res = JOptionPane.showConfirmDialog(this,
                    "Replace current tasks with the default demonstration sample tasks?",
                    "Restore Sample Tasks", JOptionPane.YES_NO_OPTION);
            if (res == JOptionPane.YES_OPTION) {
                try {
                    taskManager.loadSampleTasks();
                    if (onDataChanged != null) onDataChanged.run();
                } catch (StorageException ex) {
                    UIUtils.showStorageError(this, ex);
                }
            }
        });

        clearBtn = new RoundedButton("Clear All Task Data",
                tm.getSoftPink(), new Color(0xF3C5DA), tm.getDangerText());
        clearBtn.addActionListener(e -> {
            int res = JOptionPane.showConfirmDialog(this,
                    "Are you sure you want to permanently delete ALL tasks?\nThis cannot be undone.",
                    "Clear All Data", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
            if (res == JOptionPane.YES_OPTION) {
                try {
                    taskManager.clearAllTasks();
                    if (onDataChanged != null) onDataChanged.run();
                } catch (StorageException ex) {
                    UIUtils.showStorageError(this, ex);
                }
            }
        });

        dataActions.add(sampleBtn);
        dataActions.add(clearBtn);

        dataCard.add(dataTitle, BorderLayout.NORTH);
        dataCard.add(dataDesc, BorderLayout.CENTER);
        dataCard.add(dataActions, BorderLayout.SOUTH);

        body.add(dataCard);
        body.add(Box.createVerticalStrut(16));

        // 3. About Card
        aboutCard = new RoundedPanel(18);
        aboutCard.setLayout(new BorderLayout(0, 10));
        aboutCard.setBorder(new EmptyBorder(20, 22, 20, 22));
        aboutCard.setAlignmentX(Component.LEFT_ALIGNMENT);
        aboutCard.setMaximumSize(new Dimension(Integer.MAX_VALUE, 180));

        aboutTitle = new JLabel("About TaskBloom");
        aboutText = new JLabel("<html>"
                + "<b>TaskBloom – Smart To-Do List Manager</b><br>"
                + "Version: <b>1.0.0</b><br>"
                + "Built with Java Swing, Java2D, and Object-Oriented Programming principles "
                + "(Encapsulation, Inheritance, Polymorphism, and Abstraction).<br>"
                + "Works 100% offline with automatic local object serialization."
                + "</html>");

        aboutCard.add(aboutTitle, BorderLayout.NORTH);
        aboutCard.add(aboutText, BorderLayout.CENTER);

        body.add(aboutCard);

        add(UIUtils.createCleanScrollPane(body), BorderLayout.CENTER);
        applyTheme();
    }

    public void applyTheme() {
        ThemeManager tm = ThemeManager.getInstance();
        titleLabel.setFont(tm.getHeadingFont(22));
        titleLabel.setForeground(tm.getMainText());
        subLabel.setFont(tm.getBodyFont(13));
        subLabel.setForeground(tm.getSecondaryText());

        appearanceCard.setBackground(tm.getCardBackground());
        appearanceCard.setBorderColor(tm.getBorderColor());
        appearanceTitle.setFont(tm.getSemiBoldFont(16));
        appearanceTitle.setForeground(tm.getMainText());
        defaultThemeLabel.setFont(tm.getBodyFont(13));
        defaultThemeLabel.setForeground(tm.getMainText());
        UIUtils.styleComboBox(defaultThemeCombo);

        if (tm.isDarkMode()) {
            lightBtn.setColors(tm.getSurfaceMuted(), tm.getLightLavender(), tm.getMainText());
            darkBtn.setColors(tm.getPrimaryPurple(), tm.getPrimaryPurpleHover(), Color.WHITE);
        } else {
            lightBtn.setColors(tm.getPrimaryPurple(), tm.getPrimaryPurpleHover(), Color.WHITE);
            darkBtn.setColors(tm.getSurfaceMuted(), tm.getLightLavender(), tm.getMainText());
        }

        dataCard.setBackground(tm.getCardBackground());
        dataCard.setBorderColor(tm.getBorderColor());
        dataTitle.setFont(tm.getSemiBoldFont(16));
        dataTitle.setForeground(tm.getMainText());
        dataDesc.setFont(tm.getBodyFont(13));
        dataDesc.setForeground(tm.getSecondaryText());

        sampleBtn.setColors(tm.getLightBlue(), tm.getLightLavender(), tm.getMainText());
        clearBtn.setColors(tm.getSoftPink(), new Color(0xF3C5DA), tm.getDangerText());

        aboutCard.setBackground(tm.getCardBackground());
        aboutCard.setBorderColor(tm.getBorderColor());
        aboutTitle.setFont(tm.getSemiBoldFont(16));
        aboutTitle.setForeground(tm.getMainText());
        aboutText.setFont(tm.getBodyFont(13));
        aboutText.setForeground(tm.getSecondaryText());

        repaint();
    }
}
