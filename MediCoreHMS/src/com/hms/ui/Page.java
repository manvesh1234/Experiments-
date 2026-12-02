package com.hms.ui;

import com.hms.service.Hospital;

import javax.swing.*;
import java.awt.*;

/** Base class for every screen in the main window. */
abstract class Page extends JPanel {
    protected final Hospital h = Hospital.get();

    Page() {
        super(new BorderLayout(0, 20));
        setBackground(Theme.BG);
        setBorder(BorderFactory.createEmptyBorder(28, 32, 20, 32));
    }

    /** Reload data from the service. */
    abstract void refresh();

    protected JComponent header(String title, String subtitle, JComponent right) {
        JPanel p = new JPanel(new BorderLayout());
        p.setOpaque(false);
        JPanel t = new JPanel(new GridLayout(2, 1, 0, 2));
        t.setOpaque(false);
        t.add(Widgets.label(title, Font.BOLD, 26f, Theme.TEXT));
        t.add(Widgets.label(subtitle, Font.PLAIN, 13.5f, Theme.MUTED));
        p.add(t, BorderLayout.WEST);
        if (right != null) p.add(right, BorderLayout.EAST);
        return p;
    }
}
