package components;

import javax.swing.*;
import java.awt.*;
import java.awt.geom.*;

/**
 * Draws crisp, minimal Java2D vector line icons for TaskBloom.
 * Replaces emojis with consistent geometric icons.
 */
public class IconDrawer {

    public enum IconType {
        BLOOM_LOGO,
        DASHBOARD,
        ALL_TASKS,
        MY_DAY,
        UPCOMING,
        COMPLETED,
        CATEGORIES,
        SETTINGS,
        SEARCH,
        PLUS,
        EDIT,
        DELETE,
        RESTORE,
        DETAILS,
        SUN,
        MOON,
        CHECK
    }

    public static Icon createIcon(IconType type, int size, Color color) {
        return new Icon() {
            @Override
            public void paintIcon(Component c, Graphics g, int x, int y) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE);
                g2.translate(x, y);
                drawIcon(g2, type, size, color);
                g2.dispose();
            }

            @Override
            public int getIconWidth() {
                return size;
            }

            @Override
            public int getIconHeight() {
                return size;
            }
        };
    }

    public static void drawIcon(Graphics2D g2, IconType type, int s, Color color) {
        g2.setColor(color);
        float strokeWidth = Math.max(1.5f, s / 11f);
        g2.setStroke(new BasicStroke(strokeWidth, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));

        double pad = s * 0.16;
        double w = s - 2 * pad;
        double h = s - 2 * pad;
        double cx = s / 2.0;
        double cy = s / 2.0;

        switch (type) {
            case BLOOM_LOGO: {
                // Stylized 4-petal lavender bloom with center dot
                double r = s * 0.18;
                g2.fill(new Ellipse2D.Double(cx - r, pad, r * 2, r * 2));
                g2.fill(new Ellipse2D.Double(cx - r, s - pad - r * 2, r * 2, r * 2));
                g2.fill(new Ellipse2D.Double(pad, cy - r, r * 2, r * 2));
                g2.fill(new Ellipse2D.Double(s - pad - r * 2, cy - r, r * 2, r * 2));
                g2.setColor(Color.WHITE);
                double cr = s * 0.12;
                g2.fill(new Ellipse2D.Double(cx - cr, cy - cr, cr * 2, cr * 2));
                break;
            }
            case DASHBOARD: {
                double box = w * 0.42;
                double gap = w * 0.16;
                g2.draw(new RoundRectangle2D.Double(pad, pad, box, box, 3, 3));
                g2.draw(new RoundRectangle2D.Double(pad + box + gap, pad, box, box, 3, 3));
                g2.draw(new RoundRectangle2D.Double(pad, pad + box + gap, box, box, 3, 3));
                g2.draw(new RoundRectangle2D.Double(pad + box + gap, pad + box + gap, box, box, 3, 3));
                break;
            }
            case ALL_TASKS: {
                double y1 = pad + h * 0.2;
                double y2 = pad + h * 0.5;
                double y3 = pad + h * 0.8;
                g2.draw(new Line2D.Double(pad + w * 0.28, y1, pad + w, y1));
                g2.draw(new Line2D.Double(pad + w * 0.28, y2, pad + w, y2));
                g2.draw(new Line2D.Double(pad + w * 0.28, y3, pad + w, y3));
                g2.fill(new Ellipse2D.Double(pad, y1 - 1.5, 3, 3));
                g2.fill(new Ellipse2D.Double(pad, y2 - 1.5, 3, 3));
                g2.fill(new Ellipse2D.Double(pad, y3 - 1.5, 3, 3));
                break;
            }
            case MY_DAY:
            case SUN: {
                double r = w * 0.24;
                g2.draw(new Ellipse2D.Double(cx - r, cy - r, r * 2, r * 2));
                for (int i = 0; i < 8; i++) {
                    double angle = i * Math.PI / 4.0;
                    double r1 = w * 0.36;
                    double r2 = w * 0.48;
                    g2.draw(new Line2D.Double(
                            cx + Math.cos(angle) * r1, cy + Math.sin(angle) * r1,
                            cx + Math.cos(angle) * r2, cy + Math.sin(angle) * r2));
                }
                break;
            }
            case UPCOMING: {
                g2.draw(new RoundRectangle2D.Double(pad, pad + h * 0.12, w, h * 0.85, 4, 4));
                g2.draw(new Line2D.Double(pad, pad + h * 0.38, pad + w, pad + h * 0.38));
                g2.draw(new Line2D.Double(pad + w * 0.3, pad, pad + w * 0.3, pad + h * 0.2));
                g2.draw(new Line2D.Double(pad + w * 0.7, pad, pad + w * 0.7, pad + h * 0.2));
                break;
            }
            case COMPLETED: {
                g2.draw(new Ellipse2D.Double(pad, pad, w, h));
                g2.draw(new Line2D.Double(pad + w * 0.28, cy, cx - w * 0.04, pad + h * 0.68));
                g2.draw(new Line2D.Double(cx - w * 0.04, pad + h * 0.68, pad + w * 0.74, pad + h * 0.34));
                break;
            }
            case CATEGORIES: {
                Path2D tag = new Path2D.Double();
                tag.moveTo(pad, pad + h * 0.45);
                tag.lineTo(pad, pad);
                tag.lineTo(pad + w * 0.45, pad);
                tag.lineTo(pad + w, pad + h * 0.55);
                tag.lineTo(pad + w * 0.55, pad + h);
                tag.closePath();
                g2.draw(tag);
                g2.fill(new Ellipse2D.Double(pad + w * 0.2, pad + h * 0.2, 3, 3));
                break;
            }
            case SETTINGS: {
                double r = w * 0.22;
                g2.draw(new Ellipse2D.Double(cx - r, cy - r, r * 2, r * 2));
                for (int i = 0; i < 6; i++) {
                    double angle = i * Math.PI / 3.0;
                    double r1 = w * 0.34;
                    double r2 = w * 0.48;
                    g2.draw(new Line2D.Double(
                            cx + Math.cos(angle) * r1, cy + Math.sin(angle) * r1,
                            cx + Math.cos(angle) * r2, cy + Math.sin(angle) * r2));
                }
                break;
            }
            case SEARCH: {
                double r = w * 0.33;
                g2.draw(new Ellipse2D.Double(pad, pad, r * 2, r * 2));
                g2.draw(new Line2D.Double(pad + r * 1.75, pad + r * 1.75, pad + w, pad + h));
                break;
            }
            case PLUS: {
                g2.draw(new Line2D.Double(cx, pad + 1, cx, s - pad - 1));
                g2.draw(new Line2D.Double(pad + 1, cy, s - pad - 1, cy));
                break;
            }
            case EDIT: {
                g2.draw(new Line2D.Double(pad + w * 0.15, pad + h * 0.85, pad + w * 0.82, pad + h * 0.18));
                g2.draw(new Line2D.Double(pad + w * 0.65, pad + h * 0.15, pad + w * 0.88, pad + h * 0.38));
                g2.draw(new Line2D.Double(pad + w * 0.1, pad + h * 0.9, pad + w * 0.3, pad + h * 0.85));
                break;
            }
            case DELETE: {
                g2.draw(new Line2D.Double(pad + w * 0.1, pad + h * 0.22, pad + w * 0.9, pad + h * 0.22));
                g2.draw(new Line2D.Double(pad + w * 0.35, pad + h * 0.1, pad + w * 0.65, pad + h * 0.1));
                g2.draw(new RoundRectangle2D.Double(pad + w * 0.2, pad + h * 0.22, w * 0.6, h * 0.72, 3, 3));
                break;
            }
            case RESTORE: {
                Arc2D arc = new Arc2D.Double(pad + w * 0.1, pad + h * 0.1, w * 0.8, h * 0.8, 45, 270, Arc2D.OPEN);
                g2.draw(arc);
                g2.draw(new Line2D.Double(pad + w * 0.15, pad + h * 0.25, pad + w * 0.35, pad + h * 0.25));
                g2.draw(new Line2D.Double(pad + w * 0.15, pad + h * 0.25, pad + w * 0.15, pad + h * 0.45));
                break;
            }
            case DETAILS: {
                g2.draw(new Ellipse2D.Double(pad, pad, w, h));
                g2.draw(new Line2D.Double(cx, cy - h * 0.05, cx, pad + h * 0.72));
                g2.fill(new Ellipse2D.Double(cx - 1.2, pad + h * 0.22, 2.4, 2.4));
                break;
            }
            case MOON: {
                Area outer = new Area(new Ellipse2D.Double(pad, pad, w, h));
                Area inner = new Area(new Ellipse2D.Double(pad + w * 0.32, pad - h * 0.1, w * 0.85, h * 0.85));
                outer.subtract(inner);
                g2.fill(outer);
                break;
            }
            case CHECK: {
                g2.draw(new Line2D.Double(pad + w * 0.18, cy, cx - w * 0.05, pad + h * 0.72));
                g2.draw(new Line2D.Double(cx - w * 0.05, pad + h * 0.72, pad + w * 0.82, pad + h * 0.26));
                break;
            }
        }
    }
}
