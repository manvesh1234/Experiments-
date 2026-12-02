package com.hms.ui;

import com.hms.model.*;

import javax.swing.*;
import java.awt.*;
import java.time.LocalDate;
import java.time.format.TextStyle;
import java.util.*;
import java.util.List;
import java.util.function.Consumer;

class DashboardPage extends Page {
    private final StatCard patients = new StatCard("Patients", Theme.INFO, "Registered patients");
    private final StatCard doctors = new StatCard("Doctors", Theme.PURPLE, "Doctors available");
    private final StatCard admitted = new StatCard("Admissions", Theme.ACCENT, "Currently admitted");
    private final StatCard revenue = new StatCard("Rupee", Theme.OK, "Revenue collected");
    private final StatCard dues = new StatCard("Clock", Theme.WARN, "Pending dues");
    private final Widgets.Table recent = new Widgets.Table("ID", "Patient", "Doctor", "Bed", "Admitted On", "Status");
    private final Chart occupancy = new Chart(true), trend = new Chart(false);

    DashboardPage(Consumer<String> nav) {
        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        actions.setOpaque(false);
        Widgets.Btn a = Widgets.secondary("+ Register Patient"), b = Widgets.primary("+ Admit Patient");
        a.addActionListener(e -> nav.accept("Patients"));
        b.addActionListener(e -> { if (Flows.admit(this)) refresh(); });
        actions.add(a); actions.add(b);
        add(header("Dashboard", "Good day — here's what's happening at " + com.hms.service.Hospital.NAME, actions), BorderLayout.NORTH);

        JPanel body = new JPanel(new GridBagLayout());
        body.setOpaque(false);
        GridBagConstraints c = new GridBagConstraints();
        c.fill = GridBagConstraints.BOTH; c.weightx = 1; c.insets = new Insets(0, 0, 14, 0);

        JPanel stats = new JPanel(new GridLayout(1, 5, 12, 0));
        stats.setOpaque(false);
        for (StatCard s : new StatCard[]{patients, doctors, admitted, revenue, dues}) stats.add(s);
        c.gridy = 0; c.weighty = 0; body.add(stats, c);

        JPanel charts = new JPanel(new GridLayout(1, 2, 14, 0));
        charts.setOpaque(false);
        charts.add(cardOf("Bed occupancy", "Live by ward type", occupancy));
        charts.add(cardOf("Admissions", "Last 7 days", trend));
        c.gridy = 1; c.weighty = 0.42; body.add(charts, c);

        recent.setRowHeight(38);
        JScrollPane sp = Widgets.scroll(recent);
        sp.setBorder(BorderFactory.createLineBorder(Theme.BORDER));
        c.gridy = 2; c.weighty = 0.58; c.insets = new Insets(0, 0, 0, 0);
        body.add(cardOf("Recent admissions", "Latest patients admitted", sp), c);
        add(body, BorderLayout.CENTER);
    }

    private Widgets.Card cardOf(String title, String sub, JComponent content) {
        Widgets.Card card = new Widgets.Card(new BorderLayout(0, 10));
        JPanel t = Widgets.clear(new FlowLayout(FlowLayout.LEFT, 8, 0));
        t.add(Widgets.label(title, Font.BOLD, 15f, Theme.TEXT));
        t.add(Widgets.label(sub, Font.PLAIN, 12.5f, Theme.MUTED));
        card.add(t, BorderLayout.NORTH);
        card.add(content, BorderLayout.CENTER);
        return card;
    }

    @Override void refresh() {
        patients.set(String.valueOf(h.patients().size()));
        long av = h.doctors().stream().filter(d -> d.available).count();
        doctors.set(av + " / " + h.doctors().size());
        admitted.set(String.valueOf(h.admittedNow()));
        revenue.set(Fmt.money(h.revenueCollected()).replace(".00", ""));
        dues.set(Fmt.money(h.pendingDues()).replace(".00", ""));
        occupancy.repaint(); trend.repaint();

        recent.m().setRowCount(0);
        List<Admission> all = new ArrayList<>(h.admissions());
        Collections.reverse(all);
        for (Admission a : all.subList(0, Math.min(6, all.size()))) {
            Patient p = h.findPatient(a.patientId); Doctor d = h.findDoctor(a.doctorId);
            recent.m().addRow(new Object[]{a.id, p.name, d.name, a.room + " · " + a.roomType.label, a.admittedOn, a.status()});
        }
        recent.getColumnModel().getColumn(0).setMaxWidth(80);
        recent.fitColumns();
    }

    // ------------------------------------------------------------ stat card
    private static class StatCard extends Widgets.Card {
        private final JLabel value = Widgets.label("0", Font.BOLD, 24f, Theme.TEXT);

        StatCard(String icon, Color color, String label) {
            super(new BorderLayout(14, 0));
            setBorder(BorderFactory.createEmptyBorder(16, 16, 20, 12));
            JComponent ic = new JComponent() {
                @Override protected void paintComponent(Graphics g0) {
                    Graphics2D g = (Graphics2D) g0.create();
                    Widgets.aa(g);
                    g.setColor(new Color(color.getRed(), color.getGreen(), color.getBlue(), 30));
                    g.fillRoundRect(0, 0, 46, 46, 14, 14);
                    Icons.paint(g, icon, 13, 13, 20, color);
                    g.dispose();
                }
            };
            ic.setPreferredSize(new Dimension(46, 46));
            JPanel t = Widgets.clear(new GridLayout(2, 1, 0, 0));
            t.add(value);
            t.add(Widgets.label(label, Font.PLAIN, 12.5f, Theme.MUTED));
            JPanel west = Widgets.clear(new GridBagLayout());
            west.add(ic);
            add(west, BorderLayout.WEST);
            add(t, BorderLayout.CENTER);
        }
        void set(String v) { value.setText(v); }
    }

    // ---------------------------------------------------------------- charts
    private class Chart extends JComponent {
        private final boolean occupancyMode;
        Chart(boolean occ) { occupancyMode = occ; setPreferredSize(new Dimension(200, 120)); }

        @Override protected void paintComponent(Graphics g0) {
            Graphics2D g = (Graphics2D) g0.create();
            Widgets.aa(g);
            if (occupancyMode) paintOccupancy(g); else paintTrend(g);
            g.dispose();
        }

        private void paintOccupancy(Graphics2D g) {
            RoomType[] types = RoomType.values();
            Color[] cols = {Theme.INFO, Theme.PURPLE, Theme.ACCENT, Theme.DANGER};
            int rowH = Math.max(30, getHeight() / types.length);
            for (int i = 0; i < types.length; i++) {
                int occ = h.occupiedBeds(types[i]), cap = types[i].beds;
                int y = i * rowH + 4, w = getWidth();
                g.setFont(Theme.font(Font.PLAIN, 12.5f));
                g.setColor(Theme.TEXT);
                g.drawString(types[i].label, 0, y + 12);
                g.setColor(Theme.MUTED);
                String s = occ + " / " + cap + " beds";
                g.drawString(s, w - g.getFontMetrics().stringWidth(s), y + 12);
                g.setColor(new Color(0xEEF2F7));
                g.fillRoundRect(0, y + 18, w, 8, 8, 8);
                g.setColor(cols[i]);
                g.fillRoundRect(0, y + 18, Math.max(occ == 0 ? 0 : 8, (int) (w * (occ / (double) cap))), 8, 8, 8);
            }
        }

        private void paintTrend(Graphics2D g) {
            int[] data = h.admissionsLast7Days();
            int max = Math.max(3, Arrays.stream(data).max().orElse(1));
            int w = getWidth(), hh = getHeight() - 22, slot = w / 7, bw = Math.min(34, slot - 14);
            g.setColor(new Color(0xEEF2F7));
            for (int i = 0; i <= 3; i++) { int y = 14 + (hh - 14) * i / 3; g.drawLine(0, y, w, y); }
            LocalDate today = LocalDate.now();
            for (int i = 0; i < 7; i++) {
                int bh = (int) ((hh - 14) * (data[i] / (double) max));
                int x = i * slot + (slot - bw) / 2, y = hh - bh;
                boolean last = i == 6;
                g.setColor(last ? Theme.ACCENT : new Color(0x99DEDB));
                if (bh > 0) g.fillRoundRect(x, y, bw, bh + 6, 10, 10);
                g.setFont(Theme.font(Font.BOLD, 12f));
                g.setColor(Theme.TEXT);
                String v = String.valueOf(data[i]);
                if (data[i] > 0) g.drawString(v, x + (bw - g.getFontMetrics().stringWidth(v)) / 2, y - 4);
                g.setFont(Theme.font(Font.PLAIN, 11.5f));
                g.setColor(Theme.MUTED);
                String d = today.minusDays(6 - i).getDayOfWeek().getDisplayName(TextStyle.SHORT, Locale.ENGLISH);
                g.drawString(d, x + (bw - g.getFontMetrics().stringWidth(d)) / 2, getHeight() - 4);
            }
        }
    }
}
