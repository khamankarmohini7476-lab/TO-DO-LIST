package components;

import theme.ThemeManager;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.geom.RoundRectangle2D;

/**
 * Custom progress panel with a rounded progress bar, completion percentage,
 * and completed vs pending task breakdown.
 */
public class ProgressPanel extends RoundedPanel {
    private final JLabel titleLabel;
    private final JLabel percentLabel;
    private final JLabel summaryLabel;
    private final CustomProgressBar progressBar;

    public ProgressPanel(String title) {
        super(18);
        setLayout(new BorderLayout(0, 12));
        setBorder(new EmptyBorder(18, 22, 18, 22));

        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);

        titleLabel = new JLabel(title);
        percentLabel = new JLabel("0%");

        header.add(titleLabel, BorderLayout.WEST);
        header.add(percentLabel, BorderLayout.EAST);

        progressBar = new CustomProgressBar();
        summaryLabel = new JLabel("0 completed • 0 remaining");

        add(header, BorderLayout.NORTH);
        add(progressBar, BorderLayout.CENTER);
        add(summaryLabel, BorderLayout.SOUTH);

        applyTheme();
    }

    public void updateProgress(int completed, int pending) {
        int total = completed + pending;
        int pct = total == 0 ? 0 : (int) Math.round((completed * 100.0) / total);
        percentLabel.setText(pct + "%");
        progressBar.setPercentage(pct);
        summaryLabel.setText(completed + " completed  •  " + pending + " pending");
    }

    public void applyTheme() {
        ThemeManager tm = ThemeManager.getInstance();
        setBackground(tm.getCardBackground());
        setBorderColor(tm.getBorderColor());

        titleLabel.setFont(tm.getSemiBoldFont(15));
        titleLabel.setForeground(tm.getMainText());

        percentLabel.setFont(tm.getHeadingFont(18));
        percentLabel.setForeground(tm.getPrimaryPurple());

        summaryLabel.setFont(tm.getBodyFont(12.5f));
        summaryLabel.setForeground(tm.getSecondaryText());

        progressBar.repaint();
        repaint();
    }

    private static class CustomProgressBar extends JComponent {
        private int percentage = 0;

        CustomProgressBar() {
            setPreferredSize(new Dimension(200, 14));
        }

        void setPercentage(int percentage) {
            this.percentage = Math.max(0, Math.min(100, percentage));
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            ThemeManager tm = ThemeManager.getInstance();
            int w = getWidth();
            int h = getHeight();

            g2.setColor(tm.getSurfaceMuted());
            g2.fill(new RoundRectangle2D.Double(0, 0, w, h, h, h));

            if (percentage > 0) {
                int fillW = Math.max(h, (int) Math.round(w * (percentage / 100.0)));
                GradientPaint gp = new GradientPaint(
                        0, 0, tm.getPrimaryPurple(),
                        fillW, 0, new Color(0xB69CEB)
                );
                g2.setPaint(gp);
                g2.fill(new RoundRectangle2D.Double(0, 0, fillW, h, h, h));
            }
            g2.dispose();
        }
    }
}
