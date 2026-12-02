package com.hms.ui;

import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.*;
import java.util.List;
import java.util.function.Consumer;

/** Dark navigation rail with brand, nav items and user block. */
class Sidebar extends JPanel {
    private final Map<String, NavItem> items = new LinkedHashMap<>();

    Sidebar(List<String> names, Consumer<String> onNav, Runnable onLogout) {
        super(new BorderLayout());
        setBackground(Theme.SIDEBAR);
        setPreferredSize(new Dimension(248, 0));

        JComponent brand = new JComponent() {
            @Override protected void paintComponent(Graphics g0) {
                Graphics2D g = (Graphics2D) g0.create();
                Widgets.aa(g);
                Icons.logo(g, 24, 26, 40);
                g.setColor(Color.WHITE);
                g.setFont(Theme.font(Font.BOLD, 19f));
                g.drawString("MediCore", 74, 44);
                g.setColor(new Color(0x7C8DA6));
                g.setFont(Theme.font(Font.PLAIN, 11.5f));
                g.drawString("HOSPITAL MANAGEMENT", 75, 61);
                g.dispose();
            }
        };
        brand.setPreferredSize(new Dimension(0, 92));
        add(brand, BorderLayout.NORTH);

        JPanel nav = new JPanel();
        nav.setOpaque(false);
        nav.setLayout(new BoxLayout(nav, BoxLayout.Y_AXIS));
        nav.setBorder(BorderFactory.createEmptyBorder(8, 14, 0, 14));
        JLabel menu = Widgets.label("MENU", Font.BOLD, 10.5f, new Color(0x5B6E8A));
        menu.setBorder(BorderFactory.createEmptyBorder(0, 12, 8, 0));
        menu.setAlignmentX(0f);
        nav.add(menu);
        for (String n : names) {
            NavItem it = new NavItem(n, () -> onNav.accept(n));
            items.put(n, it);
            nav.add(it);
            nav.add(Box.createVerticalStrut(4));
        }
        add(nav, BorderLayout.CENTER);

        JComponent user = new JComponent() {
            private boolean hover;
            { addMouseListener(new MouseAdapter() {
                @Override public void mouseEntered(MouseEvent e) { hover = true; repaint(); }
                @Override public void mouseExited(MouseEvent e) { hover = false; repaint(); }
                @Override public void mouseClicked(MouseEvent e) { onLogout.run(); }
              });
              setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
              setToolTipText("Sign out"); }
            @Override protected void paintComponent(Graphics g0) {
                Graphics2D g = (Graphics2D) g0.create();
                Widgets.aa(g);
                g.setColor(hover ? Theme.SIDEBAR_HI : new Color(0x101F35));
                g.fillRoundRect(0, 0, getWidth(), getHeight(), 14, 14);
                g.setColor(Theme.ACCENT);
                g.fillOval(12, 12, 36, 36);
                g.setColor(Color.WHITE);
                g.setFont(Theme.font(Font.BOLD, 15f));
                g.drawString("A", 25, 36);
                g.setFont(Theme.font(Font.BOLD, 13f));
                g.drawString("Administrator", 58, 28);
                g.setColor(new Color(0x7C8DA6));
                g.setFont(Theme.font(Font.PLAIN, 11.5f));
                g.drawString("Click to sign out", 58, 44);
                g.dispose();
            }
        };
        user.setPreferredSize(new Dimension(0, 60));
        JPanel wrap = new JPanel(new BorderLayout());
        wrap.setOpaque(false);
        wrap.setBorder(BorderFactory.createEmptyBorder(0, 14, 18, 14));
        wrap.add(user);
        add(wrap, BorderLayout.SOUTH);
    }

    void select(String name) { items.forEach((k, v) -> v.setSelected(k.equals(name))); }

    private static class NavItem extends JComponent {
        private final String name;
        private boolean selected, hover;

        NavItem(String name, Runnable action) {
            this.name = name;
            setPreferredSize(new Dimension(0, 46));
            setMaximumSize(new Dimension(Integer.MAX_VALUE, 46));
            setAlignmentX(0f);
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            addMouseListener(new MouseAdapter() {
                @Override public void mouseEntered(MouseEvent e) { hover = true; repaint(); }
                @Override public void mouseExited(MouseEvent e) { hover = false; repaint(); }
                @Override public void mouseClicked(MouseEvent e) { action.run(); }
            });
        }
        void setSelected(boolean s) { selected = s; repaint(); }

        @Override protected void paintComponent(Graphics g0) {
            Graphics2D g = (Graphics2D) g0.create();
            Widgets.aa(g);
            if (selected || hover) {
                g.setColor(selected ? Theme.SIDEBAR_HI : new Color(0x101F35));
                g.fillRoundRect(0, 0, getWidth(), getHeight(), 12, 12);
            }
            if (selected) { g.setColor(Theme.ACCENT); g.fillRoundRect(0, 11, 4, getHeight() - 22, 4, 4); }
            Color fg = selected ? Color.WHITE : new Color(0x9AA9C0);
            Icons.paint(g, name, 18, (getHeight() - 17) / 2, 17, selected ? new Color(0x2DD4CE) : fg);
            g.setColor(fg);
            g.setFont(Theme.font(selected ? Font.BOLD : Font.PLAIN, 14f));
            FontMetrics fm = g.getFontMetrics();
            g.drawString(name, 48, (getHeight() + fm.getAscent() - fm.getDescent()) / 2);
            g.dispose();
        }
    }
}
