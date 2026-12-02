package com.hms.ui;

import javax.swing.*;
import java.awt.*;
import java.awt.event.KeyEvent;
import java.util.function.Supplier;

/** Reusable modal form: two-column grid, inline validation, Enter/Esc handling. */
public class FormDialog extends JDialog {
    private final JPanel grid = Widgets.clear(new GridBagLayout());
    private final JLabel error = Widgets.label(" ", Font.PLAIN, 12.5f, Theme.DANGER);
    private final Widgets.Btn okBtn;
    private Supplier<String> validator = () -> null;
    private boolean ok;
    private int row, col;

    public FormDialog(Component parent, String title, String subtitle, String okText) {
        super(parent == null ? null : SwingUtilities.getWindowAncestor(parent), title, ModalityType.APPLICATION_MODAL);
        JPanel head = Widgets.clear(new GridLayout(2, 1, 0, 2));
        head.add(Widgets.label(title, Font.BOLD, 19f, Theme.TEXT));
        head.add(Widgets.label(subtitle, Font.PLAIN, 13f, Theme.MUTED));

        okBtn = Widgets.primary(okText);
        Widgets.Btn cancel = Widgets.secondary("Cancel");
        cancel.addActionListener(e -> dispose());
        okBtn.addActionListener(e -> {
            String msg = validator.get();
            if (msg != null) { error.setText(msg); return; }
            ok = true; dispose();
        });
        JPanel btns = Widgets.clear(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        btns.add(cancel); btns.add(okBtn);

        JPanel south = Widgets.clear(new BorderLayout(0, 12));
        south.add(error, BorderLayout.NORTH);
        south.add(btns, BorderLayout.CENTER);

        JPanel root = new JPanel(new BorderLayout(0, 20));
        root.setBackground(Color.WHITE);
        root.setBorder(BorderFactory.createEmptyBorder(26, 28, 22, 28));
        root.add(head, BorderLayout.NORTH);
        root.add(grid, BorderLayout.CENTER);
        root.add(south, BorderLayout.SOUTH);
        setContentPane(root);
        getRootPane().setDefaultButton(okBtn);
        getRootPane().registerKeyboardAction(e -> dispose(), KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0),
                JComponent.WHEN_IN_FOCUSED_WINDOW);
        setResizable(false);
    }

    private <T extends JComponent> T place(String label, T comp, boolean wide) {
        if (wide && col == 1) { col = 0; row++; }
        GridBagConstraints c = new GridBagConstraints();
        c.gridx = col; c.gridy = row * 2;
        c.gridwidth = wide ? 2 : 1;
        c.anchor = GridBagConstraints.WEST;
        c.insets = new Insets(0, col == 1 ? 8 : 0, 4, col == 0 && !wide ? 8 : 0);
        grid.add(Widgets.label(label, Font.BOLD, 12f, Theme.MUTED), c);

        GridBagConstraints f = new GridBagConstraints();
        f.gridx = col; f.gridy = row * 2 + 1;
        f.gridwidth = wide ? 2 : 1;
        f.fill = GridBagConstraints.HORIZONTAL;
        f.weightx = 1;
        f.insets = new Insets(0, col == 1 ? 8 : 0, 14, col == 0 && !wide ? 8 : 0);
        comp.setPreferredSize(new Dimension(wide ? 440 : 216, comp.getPreferredSize().height));
        grid.add(comp, f);
        if (wide || col == 1) { col = 0; row++; } else col = 1;
        return comp;
    }

    public <T extends JComponent> T add(String label, T comp)     { return place(label, comp, false); }
    public <T extends JComponent> T addWide(String label, T comp) { return place(label, comp, true); }
    public void addInfo(JComponent c) {
        if (col == 1) { col = 0; row++; }
        GridBagConstraints g = new GridBagConstraints();
        g.gridx = 0; g.gridy = row * 2; g.gridwidth = 2; g.gridheight = 2;
        g.fill = GridBagConstraints.HORIZONTAL; g.weightx = 1; g.insets = new Insets(0, 0, 14, 0);
        grid.add(c, g);
        row++;
    }

    public FormDialog validate(Supplier<String> v) { validator = v; return this; }

    public boolean showDialog() {
        pack();
        setLocationRelativeTo(getOwner());
        setVisible(true);
        return ok;
    }
}
