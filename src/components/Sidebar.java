package components;

import theme.ThemeManager;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.RoundRectangle2D;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Lavender sidebar navigation component with TaskBloom branding.
 */
public class Sidebar extends JPanel {

    public enum NavPage {
        DASHBOARD("Dashboard", IconDrawer.IconType.DASHBOARD),
        ALL_TASKS("All Tasks", IconDrawer.IconType.ALL_TASKS),
        MY_DAY("My Day", IconDrawer.IconType.MY_DAY),
        UPCOMING("Upcoming", IconDrawer.IconType.UPCOMING),
        COMPLETED("Completed", IconDrawer.IconType.COMPLETED),
        CATEGORIES("Categories", IconDrawer.IconType.CATEGORIES),
        SETTINGS("Settings", IconDrawer.IconType.SETTINGS);

        private final String label;
        private final IconDrawer.IconType iconType;

        NavPage(String label, IconDrawer.IconType iconType) {
            this.label = label;
            this.iconType = iconType;
        }

        public String getLabel() {
            return label;
        }

        public IconDrawer.IconType getIconType() {
            return iconType;
        }
    }

    public interface NavigationListener {
        void onNavigate(NavPage page);
    }

    private final Map<NavPage, NavItemButton> navButtons = new LinkedHashMap<>();
    private NavPage activePage = NavPage.DASHBOARD;

    private final JLabel brandTitle;
    private final JLabel brandSub;
    private final JLabel logoIconLabel;
    private final JLabel footerLabel;

    public Sidebar(NavigationListener listener) {
        setPreferredSize(new Dimension(235, 700));
        setLayout(new BorderLayout());
        setBorder(new EmptyBorder(24, 16, 20, 16));

        // Brand Header
        JPanel brandPanel = new JPanel(new BorderLayout(12, 0));
        brandPanel.setOpaque(false);
        brandPanel.setBorder(new EmptyBorder(0, 6, 26, 6));

        logoIconLabel = new JLabel();
        JPanel brandText = new JPanel();
        brandText.setOpaque(false);
        brandText.setLayout(new BoxLayout(brandText, BoxLayout.Y_AXIS));

        brandTitle = new JLabel("TaskBloom");
        brandSub = new JLabel("Smart To-Do");
        brandText.add(brandTitle);
        brandText.add(brandSub);

        brandPanel.add(logoIconLabel, BorderLayout.WEST);
        brandPanel.add(brandText, BorderLayout.CENTER);
        add(brandPanel, BorderLayout.NORTH);

        // Navigation Items
        JPanel navList = new JPanel();
        navList.setOpaque(false);
        navList.setLayout(new BoxLayout(navList, BoxLayout.Y_AXIS));

        for (NavPage page : NavPage.values()) {
            NavItemButton btn = new NavItemButton(page, () -> {
                setActivePage(page);
                if (listener != null) {
                    listener.onNavigate(page);
                }
            });
            navButtons.put(page, btn);
            navList.add(btn);
            navList.add(Box.createVerticalStrut(6));
        }

        add(navList, BorderLayout.CENTER);

        // Footer
        footerLabel = new JLabel("Java OOP Activity • Offline");
        footerLabel.setBorder(new EmptyBorder(10, 8, 0, 8));
        add(footerLabel, BorderLayout.SOUTH);

        applyTheme();
    }

    public void setActivePage(NavPage page) {
        this.activePage = page;
        for (Map.Entry<NavPage, NavItemButton> entry : navButtons.entrySet()) {
            entry.getValue().setActive(entry.getKey() == page);
        }
        repaint();
    }

    public NavPage getActivePage() {
        return activePage;
    }

    public void applyTheme() {
        ThemeManager tm = ThemeManager.getInstance();
        setBackground(tm.getSidebarBackground());

        logoIconLabel.setIcon(IconDrawer.createIcon(IconDrawer.IconType.BLOOM_LOGO, 34, tm.getPrimaryPurple()));
        brandTitle.setFont(tm.getHeadingFont(20));
        brandTitle.setForeground(tm.getMainText());

        brandSub.setFont(tm.getBodyFont(12));
        brandSub.setForeground(tm.getSecondaryText());

        footerLabel.setFont(tm.getBodyFont(11.5f));
        footerLabel.setForeground(tm.getSecondaryText());

        for (NavItemButton btn : navButtons.values()) {
            btn.applyTheme();
        }
        repaint();
    }

    private static class NavItemButton extends JPanel {
        private final NavPage page;
        private final JLabel iconLabel;
        private final JLabel textLabel;
        private boolean active = false;
        private boolean hovered = false;

        NavItemButton(NavPage page, Runnable onClick) {
            this.page = page;
            setLayout(new BorderLayout(12, 0));
            setOpaque(false);
            setMaximumSize(new Dimension(Integer.MAX_VALUE, 44));
            setPreferredSize(new Dimension(200, 44));
            setBorder(new EmptyBorder(0, 14, 0, 14));
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

            iconLabel = new JLabel();
            textLabel = new JLabel(page.getLabel());
            add(iconLabel, BorderLayout.WEST);
            add(textLabel, BorderLayout.CENTER);

            addMouseListener(new MouseAdapter() {
                @Override
                public void mouseEntered(MouseEvent e) {
                    hovered = true;
                    repaint();
                }

                @Override
                public void mouseExited(MouseEvent e) {
                    hovered = false;
                    repaint();
                }

                @Override
                public void mouseClicked(MouseEvent e) {
                    onClick.run();
                }
            });
            applyTheme();
        }

        void setActive(boolean active) {
            this.active = active;
            applyTheme();
        }

        void applyTheme() {
            ThemeManager tm = ThemeManager.getInstance();
            Color fg = active ? Color.WHITE : tm.getMainText();
            Color iconColor = active ? Color.WHITE : tm.getPrimaryPurple();
            textLabel.setFont(active ? tm.getSemiBoldFont(14) : tm.getBodyFont(14));
            textLabel.setForeground(fg);
            iconLabel.setIcon(IconDrawer.createIcon(page.getIconType(), 18, iconColor));
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            ThemeManager tm = ThemeManager.getInstance();
            if (active || hovered) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(active ? tm.getPrimaryPurple() : tm.getCardBackground());
                g2.fill(new RoundRectangle2D.Double(0, 0, getWidth(), getHeight(), 14, 14));
                g2.dispose();
            }
            super.paintComponent(g);
        }
    }
}
