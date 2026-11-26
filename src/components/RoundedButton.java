package components;

import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.RoundRectangle2D;

/**
 * Custom rounded button with smooth hover effects and optional vector icon.
 */
public class RoundedButton extends JButton {
    private Color normalBackground;
    private Color hoverBackground;
    private Color normalForeground;
    private Color borderColor;
    private int cornerRadius = 12;
    private boolean hovered = false;
    private IconDrawer.IconType iconType;
    private int iconSize = 15;

    public RoundedButton(String text, Color normalBg, Color hoverBg, Color fg) {
        this(text, null, normalBg, hoverBg, fg);
    }

    public RoundedButton(String text, IconDrawer.IconType iconType, Color normalBg, Color hoverBg, Color fg) {
        super(text);
        this.iconType = iconType;
        this.normalBackground = normalBg;
        this.hoverBackground = hoverBg;
        this.normalForeground = fg;

        setFocusPainted(false);
        setBorderPainted(false);
        setContentAreaFilled(false);
        setOpaque(false);
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        setFont(new Font("Segoe UI", Font.BOLD, 13));
        setForeground(fg);
        setMargin(new Insets(8, 16, 8, 16));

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
        });
    }

    public void setColors(Color normalBg, Color hoverBg, Color fg) {
        this.normalBackground = normalBg;
        this.hoverBackground = hoverBg;
        this.normalForeground = fg;
        setForeground(fg);
        repaint();
    }

    public void setBorderColor(Color borderColor) {
        this.borderColor = borderColor;
        repaint();
    }

    public void setCornerRadius(int cornerRadius) {
        this.cornerRadius = cornerRadius;
        repaint();
    }

    public void setIconType(IconDrawer.IconType iconType) {
        this.iconType = iconType;
        repaint();
    }

    @Override
    public Dimension getPreferredSize() {
        Dimension d = super.getPreferredSize();
        int extraIcon = (iconType != null) ? (iconSize + (getText() != null && !getText().isEmpty() ? 8 : 0)) : 0;
        return new Dimension(d.width + extraIcon + 8, Math.max(d.height, 36));
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        int w = getWidth();
        int h = getHeight();

        Color bg = hovered ? hoverBackground : normalBackground;
        if (!isEnabled()) {
            bg = new Color(bg.getRed(), bg.getGreen(), bg.getBlue(), 120);
        }

        g2.setColor(bg);
        g2.fill(new RoundRectangle2D.Double(0, 0, w - 1, h - 1, cornerRadius, cornerRadius));

        if (borderColor != null) {
            g2.setColor(borderColor);
            g2.setStroke(new BasicStroke(1f));
            g2.draw(new RoundRectangle2D.Double(0.5, 0.5, w - 1.5, h - 1.5, cornerRadius, cornerRadius));
        }

        g2.setFont(getFont());
        FontMetrics fm = g2.getFontMetrics();
        String text = getText() == null ? "" : getText();
        int textWidth = fm.stringWidth(text);
        int gap = (!text.isEmpty() && iconType != null) ? 7 : 0;
        int totalWidth = (iconType != null ? iconSize : 0) + gap + textWidth;
        int startX = (w - totalWidth) / 2;

        if (iconType != null) {
            int iconY = (h - iconSize) / 2;
            Graphics2D ig = (Graphics2D) g2.create();
            ig.translate(startX, iconY);
            IconDrawer.drawIcon(ig, iconType, iconSize, normalForeground);
            ig.dispose();
            startX += iconSize + gap;
        }

        if (!text.isEmpty()) {
            g2.setColor(normalForeground);
            int textY = (h - fm.getHeight()) / 2 + fm.getAscent();
            g2.drawString(text, startX, textY);
        }

        g2.dispose();
    }
}
