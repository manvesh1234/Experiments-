package com.hms.ui;

import javax.swing.*;
import java.awt.*;
import java.util.*;

/** Application shell: sidebar + card-switched pages. */
public class MainFrame extends JFrame {
    private final CardLayout cards = new CardLayout();
    private final JPanel stage = new JPanel(cards);
    private final Map<String, Page> pages = new LinkedHashMap<>();
    private final Sidebar sidebar;

    public MainFrame() {
        super("MediCore HMS");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(1380, 860);
        setMinimumSize(new Dimension(1200, 740));
        setLocationRelativeTo(null);

        pages.put("Dashboard", new DashboardPage(this::navigate));
        pages.put("Patients", new PatientsPage());
        pages.put("Doctors", new DoctorsPage());
        pages.put("Admissions", new AdmissionsPage());
        pages.put("Billing", new BillingPage());
        pages.put("Discharge", new DischargePage());
        pages.forEach((n, p) -> stage.add(p, n));
        stage.setBackground(Theme.BG);

        sidebar = new Sidebar(new ArrayList<>(pages.keySet()), this::navigate, this::logout);
        JPanel root = new JPanel(new BorderLayout());
        root.add(sidebar, BorderLayout.WEST);
        root.add(stage, BorderLayout.CENTER);
        setContentPane(root);
        navigate("Dashboard");
    }

    private void navigate(String name) {
        pages.get(name).refresh();
        cards.show(stage, name);
        sidebar.select(name);
    }

    private void logout() {
        if (!Dialogs.confirm(this, "Sign out?", "You will return to the login screen.", "Sign out", false)) return;
        dispose();
        new LoginFrame().setVisible(true);
    }
}
