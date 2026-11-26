package components;

import theme.ThemeManager;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

/**
 * Pastel statistic card displaying a metric count, title, and minimal icon.
 */
public class StatCard extends RoundedPanel {
    public enum AccentType {
        LAVENDER, MINT, BLUE, PINK
    }

    private final AccentType accentType;
    private final IconDrawer.IconType iconType;
    private final JLabel valueLabel;
    private final JLabel titleLabel;
    private final JLabel iconLabel;
    private final RoundedPanel iconBadge;

    public StatCard(String title, AccentType accentType, IconDrawer.IconType iconType) {
        super(18);
        this.accentType = accentType;
        this.iconType = iconType;

        setLayout(new BorderLayout(12, 6));
        setBorder(new EmptyBorder(18, 20, 18, 20));

        iconBadge = new RoundedPanel(12);
        iconBadge.setPreferredSize(new Dimension(40, 40));
        iconBadge.setLayout(new GridBagLayout());
        iconLabel = new JLabel();
        iconBadge.add(iconLabel);

        JPanel topRow = new JPanel(new BorderLayout());
        topRow.setOpaque(false);

        titleLabel = new JLabel(title);
        topRow.add(titleLabel, BorderLayout.WEST);
        topRow.add(iconBadge, BorderLayout.EAST);

        valueLabel = new JLabel("0");

        add(topRow, BorderLayout.NORTH);
        add(valueLabel, BorderLayout.CENTER);

        applyTheme();
    }

    public void setValue(int value) {
        valueLabel.setText(String.valueOf(value));
    }

    public void applyTheme() {
        ThemeManager tm = ThemeManager.getInstance();
        Color cardBg;
        switch (accentType) {
            case MINT:
                cardBg = tm.getMintGreen();
                break;
            case BLUE:
                cardBg = tm.getLightBlue();
                break;
            case PINK:
                cardBg = tm.getSoftPink();
                break;
            case LAVENDER:
            default:
                cardBg = tm.getLightLavender();
                break;
        }
        setBackground(cardBg);
        setBorderColor(tm.getBorderColor());

        iconBadge.setBackground(tm.getCardBackground());
        iconLabel.setIcon(IconDrawer.createIcon(iconType, 18, tm.getPrimaryPurple()));

        titleLabel.setFont(tm.getSemiBoldFont(13));
        titleLabel.setForeground(tm.getSecondaryText());

        valueLabel.setFont(tm.getHeadingFont(30));
        valueLabel.setForeground(tm.getMainText());
        repaint();
    }
}
