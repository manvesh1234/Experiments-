package com.hms.ui;

import javax.swing.*;
import java.awt.*;

/** Split-screen login: branded gradient on the left, form on the right. */
public class LoginFrame extends JFrame {
    private static final String USER = "admin", PASS = "admin123";

    public LoginFrame() {
        super("MediCore HMS – Sign in");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(960, 600);
        setResizable(false);
        setLocationRelativeTo(null);
        JPanel root = new JPanel(new GridLayout(1, 2));
        root.add(brandPanel());
        root.add(formPanel());
        setContentPane(root);
    }

    private JPanel brandPanel() {
        JPanel p = new JPanel() {
            @Override protected void paintComponent(Graphics g0) {
                Graphics2D g = (Graphics2D) g0.create();
                Widgets.aa(g);
                g.setPaint(new GradientPaint(0, 0, new Color(0x0B1626), getWidth(), getHeight(), new Color(0x0F766E)));
                g.fillRect(0, 0, getWidth(), getHeight());
                g.setColor(new Color(255, 255, 255, 12));
                g.fillOval(getWidth() - 230, -90, 330, 330);
                g.fillOval(-120, getHeight() - 200, 340, 340);
                g.setColor(new Color(255, 255, 255, 10));
                g.fillOval(getWidth() / 2 - 60, getHeight() / 2 + 40, 180, 180);
                Icons.logo(g, 52, 52, 52);
                g.dispose();
            }
        };
        p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
        p.setBorder(BorderFactory.createEmptyBorder(150, 52, 40, 40));
        JLabel t = Widgets.label("<html>Care, organised.<br>Every patient. Every bed.</html>", Font.BOLD, 30f, Color.WHITE);
        JLabel s = Widgets.label("<html><div style='width:320px'>One workspace for registration, admissions, billing and discharge — built for busy wards.</div></html>",
                Font.PLAIN, 14f, new Color(0xB6D4D2));
        t.setAlignmentX(0f); s.setAlignmentX(0f);
        p.add(t); p.add(Box.createVerticalStrut(14)); p.add(s); p.add(Box.createVerticalStrut(30));
        for (String f : new String[]{"Patient & doctor registry", "Live bed occupancy", "Itemised billing & invoices", "One-click discharge summaries"}) {
            JLabel l = Widgets.label("●   " + f, Font.PLAIN, 14f, Color.WHITE);
            l.setAlignmentX(0f);
            l.setBorder(BorderFactory.createEmptyBorder(5, 0, 5, 0));
            p.add(l);
        }
        return p;
    }

    private JPanel formPanel() {
        JPanel p = new JPanel(new GridBagLayout());
        p.setBackground(Color.WHITE);
        JPanel f = Widgets.clear(new GridBagLayout());
        GridBagConstraints c = new GridBagConstraints();
        c.gridx = 0; c.fill = GridBagConstraints.HORIZONTAL; c.weightx = 1; c.anchor = GridBagConstraints.WEST;

        c.gridy = 0; c.insets = new Insets(0, 0, 4, 0);
        f.add(Widgets.label("Welcome back", Font.BOLD, 28f, Theme.TEXT), c);
        c.gridy = 1; c.insets = new Insets(0, 0, 28, 0);
        f.add(Widgets.label("Sign in to continue to MediCore", Font.PLAIN, 14f, Theme.MUTED), c);

        Widgets.Field user = Widgets.field(18);
        user.setText(USER);
        JPasswordField pass = Widgets.password(18);
        c.gridy = 2; c.insets = new Insets(0, 0, 6, 0);
        f.add(Widgets.label("USERNAME", Font.BOLD, 11.5f, Theme.MUTED), c);
        c.gridy = 3; c.insets = new Insets(0, 0, 16, 0);
        user.setPreferredSize(new Dimension(320, 44));
        f.add(user, c);
        c.gridy = 4; c.insets = new Insets(0, 0, 6, 0);
        f.add(Widgets.label("PASSWORD", Font.BOLD, 11.5f, Theme.MUTED), c);
        c.gridy = 5; c.insets = new Insets(0, 0, 8, 0);
        pass.setPreferredSize(new Dimension(320, 44));
        f.add(pass, c);

        JLabel err = Widgets.label(" ", Font.PLAIN, 12.5f, Theme.DANGER);
        c.gridy = 6; c.insets = new Insets(0, 0, 14, 0);
        f.add(err, c);

        Widgets.Btn go = Widgets.primary("Sign in");
        go.setPreferredSize(new Dimension(320, 46));
        go.addActionListener(e -> {
            if (USER.equals(user.getText().trim()) && PASS.equals(new String(pass.getPassword()))) {
                dispose();
                new MainFrame().setVisible(true);
            } else {
                err.setText("Incorrect username or password.");
                pass.setText("");
            }
        });
        c.gridy = 7; c.insets = new Insets(0, 0, 18, 0);
        f.add(go, c);
        c.gridy = 8; c.insets = new Insets(0, 0, 0, 0);
        f.add(Widgets.label("Demo credentials:  admin / admin123", Font.PLAIN, 12.5f, Theme.MUTED), c);

        p.add(f);
        getRootPane().setDefaultButton(go);
        return p;
    }
}
