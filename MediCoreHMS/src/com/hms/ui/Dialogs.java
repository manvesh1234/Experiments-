package com.hms.ui;

import javax.swing.*;
import java.awt.*;

/** Styled replacements for JOptionPane. */
public final class Dialogs {
    private Dialogs() {}

    public static void info(Component p, String title, String msg)  { show(p, title, msg, Theme.INFO, "i", "OK", null, false); }
    public static void error(Component p, String msg)               { show(p, "Something went wrong", msg, Theme.DANGER, "!", "OK", null, false); }
    public static boolean confirm(Component p, String title, String msg, String yes, boolean danger) {
        return show(p, title, msg, danger ? Theme.DANGER : Theme.ACCENT, "?", yes, "Cancel", danger);
    }

    private static boolean show(Component parent, String title, String msg, Color accent, String glyph,
                                String yes, String no, boolean danger) {
        Window owner = parent == null ? null : SwingUtilities.getWindowAncestor(parent);
        JDialog dlg = new JDialog(owner, title, Dialog.ModalityType.APPLICATION_MODAL);
        boolean[] result = {false};

        JComponent icon = new JComponent() {
            @Override protected void paintComponent(Graphics g0) {
                Graphics2D g = (Graphics2D) g0.create();
                Widgets.aa(g);
                g.setColor(new Color(accent.getRed(), accent.getGreen(), accent.getBlue(), 32));
                g.fillOval(0, 0, 48, 48);
                g.setColor(accent);
                g.setFont(Theme.font(Font.BOLD, 22f));
                FontMetrics fm = g.getFontMetrics();
                g.drawString(glyph, (48 - fm.stringWidth(glyph)) / 2, (48 + fm.getAscent() - fm.getDescent()) / 2);
                g.dispose();
            }
        };
        icon.setPreferredSize(new Dimension(48, 48));

        JPanel text = Widgets.clear(new BorderLayout(0, 6));
        text.add(Widgets.label(title, Font.BOLD, 17f, Theme.TEXT), BorderLayout.NORTH);
        JLabel m = Widgets.label("<html><div style='width:300px'>" + msg.replace("\n", "<br>") + "</div>", Font.PLAIN, 13.5f, Theme.MUTED);
        text.add(m, BorderLayout.CENTER);

        JPanel top = Widgets.clear(new BorderLayout(16, 0));
        top.add(icon, BorderLayout.WEST);
        top.add(text, BorderLayout.CENTER);

        JPanel btns = Widgets.clear(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        if (no != null) {
            Widgets.Btn cancel = Widgets.secondary(no);
            cancel.addActionListener(e -> dlg.dispose());
            btns.add(cancel);
        }
        Widgets.Btn ok = danger ? Widgets.danger(yes) : Widgets.primary(yes);
        ok.addActionListener(e -> { result[0] = true; dlg.dispose(); });
        btns.add(ok);

        JPanel root = new JPanel(new BorderLayout(0, 22));
        root.setBackground(Color.WHITE);
        root.setBorder(BorderFactory.createEmptyBorder(26, 26, 20, 26));
        root.add(top, BorderLayout.CENTER);
        root.add(btns, BorderLayout.SOUTH);
        dlg.setContentPane(root);
        dlg.getRootPane().setDefaultButton(ok);
        dlg.pack();
        dlg.setResizable(false);
        dlg.setLocationRelativeTo(owner);
        dlg.setVisible(true);
        return result[0];
    }
}
