package com.hms.ui;

import javax.swing.*;
import java.awt.*;

/** Small transient notification shown at the bottom-right of the window. */
public final class Toast {
    private Toast() {}

    public static void show(Component anchor, String msg, Color color) {
        JRootPane root = SwingUtilities.getRootPane(anchor);
        if (root == null) return;
        JLayeredPane layer = root.getLayeredPane();
        JComponent t = new JComponent() {
            @Override protected void paintComponent(Graphics g0) {
                Graphics2D g = (Graphics2D) g0.create();
                Widgets.aa(g);
                g.setColor(new Color(0x0F172A));
                g.fillRoundRect(0, 0, getWidth(), getHeight(), 14, 14);
                g.setColor(color);
                g.fillRoundRect(0, 0, 5, getHeight(), 5, 5);
                g.setColor(Color.WHITE);
                g.setFont(Theme.font(Font.PLAIN, 13.5f));
                FontMetrics fm = g.getFontMetrics();
                g.drawString(msg, 22, (getHeight() + fm.getAscent() - fm.getDescent()) / 2);
                g.dispose();
            }
        };
        FontMetrics fm = root.getFontMetrics(Theme.font(Font.PLAIN, 13.5f));
        int w = fm.stringWidth(msg) + 48, h = 46;
        t.setBounds(layer.getWidth() - w - 28, layer.getHeight() - h - 28, w, h);
        layer.add(t, JLayeredPane.POPUP_LAYER);
        layer.repaint();
        Timer timer = new Timer(2800, e -> { layer.remove(t); layer.repaint(); });
        timer.setRepeats(false);
        timer.start();
    }

    public static void ok(Component c, String msg)   { show(c, msg, Theme.OK); }
    public static void warn(Component c, String msg) { show(c, msg, Theme.WARN); }
}
