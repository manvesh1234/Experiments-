package com.hms.ui;

import java.awt.*;

/** Small vector icon set painted with Java2D (no image assets needed). */
public final class Icons {
    private Icons() {}

    public static void paint(Graphics2D g0, String kind, int x, int y, int s, Color c) {
        Graphics2D g = (Graphics2D) g0.create();
        Widgets.aa(g);
        g.translate(x, y);
        g.setColor(c);
        float u = s / 10f;
        g.setStroke(new BasicStroke(Math.max(1.5f, s / 11f), BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        switch (kind) {
            case "Dashboard": {
                int a = Math.round(3.6f * u), p = Math.round(5.4f * u), o = Math.round(u);
                g.fillRoundRect(o, o, a, a, 4, 4); g.fillRoundRect(p, o, a, a, 4, 4);
                g.fillRoundRect(o, p, a, a, 4, 4); g.fillRoundRect(p, p, a, a, 4, 4);
                break;
            }
            case "Patients": {
                g.fillOval(r(3.2f * u), r(0.6f * u), r(3.6f * u), r(3.6f * u));
                g.fillArc(r(1.1f * u), r(5f * u), r(7.8f * u), r(7.8f * u), 0, 180);
                break;
            }
            case "Doctors": {
                g.fillRoundRect(r(3.7f * u), r(0.8f * u), r(2.6f * u), r(8.4f * u), 4, 4);
                g.fillRoundRect(r(0.8f * u), r(3.7f * u), r(8.4f * u), r(2.6f * u), 4, 4);
                break;
            }
            case "Admissions": {
                g.fillRoundRect(0, r(5f * u), r(10f * u), r(2.2f * u), 3, 3);
                g.fillRect(0, r(7f * u), r(1.2f * u), r(2f * u));
                g.fillRect(r(8.8f * u), r(7f * u), r(1.2f * u), r(2f * u));
                g.fillRect(0, r(2.4f * u), r(1.3f * u), r(4.6f * u));
                g.fillRoundRect(r(2.4f * u), r(2.8f * u), r(3f * u), r(1.8f * u), 4, 4);
                break;
            }
            case "Billing": {
                g.drawRoundRect(r(1.6f * u), r(0.6f * u), r(6.8f * u), r(8.8f * u), 4, 4);
                g.drawLine(r(3.2f * u), r(3.4f * u), r(6.8f * u), r(3.4f * u));
                g.drawLine(r(3.2f * u), r(5.3f * u), r(6.8f * u), r(5.3f * u));
                g.drawLine(r(3.2f * u), r(7.2f * u), r(5.2f * u), r(7.2f * u));
                break;
            }
            case "Discharge": {
                g.drawLine(r(u), r(u), r(u), r(9 * u));
                g.drawLine(r(u), r(u), r(5 * u), r(u));
                g.drawLine(r(u), r(9 * u), r(5 * u), r(9 * u));
                g.drawLine(r(3.4f * u), r(5 * u), r(9.4f * u), r(5 * u));
                g.drawLine(r(7f * u), r(2.6f * u), r(9.4f * u), r(5 * u));
                g.drawLine(r(7f * u), r(7.4f * u), r(9.4f * u), r(5 * u));
                break;
            }
            case "Clock": {
                g.drawOval(r(0.8f * u), r(0.8f * u), r(8.4f * u), r(8.4f * u));
                g.drawLine(r(5 * u), r(5 * u), r(5 * u), r(2.6f * u));
                g.drawLine(r(5 * u), r(5 * u), r(7f * u), r(6f * u));
                break;
            }
            case "Rupee": {
                g.setFont(Theme.font(Font.BOLD, s * 1.15f));
                FontMetrics fm = g.getFontMetrics();
                g.drawString("₹", (s - fm.stringWidth("₹")) / 2, (s + fm.getAscent() - fm.getDescent()) / 2 + 1);
                break;
            }
            default: break;
        }
        g.dispose();
    }

    private static int r(float v) { return Math.round(v); }

    /** Brand mark: teal rounded square with a white cross. */
    public static void logo(Graphics2D g0, int x, int y, int s) {
        Graphics2D g = (Graphics2D) g0.create();
        Widgets.aa(g);
        g.setPaint(new GradientPaint(x, y, new Color(0x14B8B2), x + s, y + s, new Color(0x0B8581)));
        g.fillRoundRect(x, y, s, s, s / 3, s / 3);
        g.setColor(Color.WHITE);
        int t = s / 5, l = s / 2;
        g.fillRoundRect(x + (s - t) / 2, y + (s - l) / 2, t, l, 4, 4);
        g.fillRoundRect(x + (s - l) / 2, y + (s - t) / 2, l, t, 4, 4);
        g.dispose();
    }
}
