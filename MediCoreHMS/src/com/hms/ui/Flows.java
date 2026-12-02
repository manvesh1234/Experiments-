package com.hms.ui;

import com.hms.model.*;
import com.hms.service.Hospital;

import javax.swing.*;
import java.awt.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.time.LocalDateTime;

/** Multi-step workflows shared by several pages: admit, discharge, charges, payments, invoices. */
final class Flows {
    private Flows() {}
    private static final Hospital H = Hospital.get();
    static final String[] MODES = {"Cash", "Card", "UPI", "Insurance", "Net Banking"};

    // ------------------------------------------------------------------ admit
    static boolean admit(Component parent) {
        java.util.List<Patient> free = new java.util.ArrayList<>();
        for (Patient p : H.patients()) if (H.activeAdmissionOf(p.id) == null) free.add(p);
        java.util.List<Doctor> docs = new java.util.ArrayList<>();
        for (Doctor d : H.doctors()) if (d.available) docs.add(d);
        if (free.isEmpty()) { Dialogs.info(parent, "No patients to admit", "Every registered patient is already admitted. Register a new patient first."); return false; }
        if (docs.isEmpty()) { Dialogs.info(parent, "No doctors available", "Mark at least one doctor as available first."); return false; }

        FormDialog f = new FormDialog(parent, "Admit Patient", "Assign a doctor and a bed", "Admit");
        Widgets.Combo<Patient> pc = f.addWide("PATIENT", new Widgets.Combo<>());
        free.forEach(pc::addItem);
        Widgets.Combo<Doctor> dc = f.addWide("ATTENDING DOCTOR", new Widgets.Combo<>());
        docs.forEach(dc::addItem);
        Widgets.Combo<RoomType> tc = f.add("WARD TYPE", Widgets.Combo.of(RoomType.values()));
        Widgets.Combo<String> rc = f.add("BED", new Widgets.Combo<>());
        Runnable fill = () -> {
            rc.removeAllItems();
            RoomType t = (RoomType) tc.getSelectedItem();
            H.freeRooms(t).forEach(rc::addItem);
        };
        tc.addActionListener(e -> fill.run());
        fill.run();
        JTextArea dx = new JTextArea();
        f.addWide("DIAGNOSIS / REASON FOR ADMISSION", Widgets.textArea(dx, 3));
        f.validate(() -> rc.getSelectedItem() == null ? "No free bed in this ward — pick another type."
                : dx.getText().trim().isEmpty() ? "Please enter a diagnosis." : null);
        if (!f.showDialog()) return false;
        try {
            Admission a = H.admit((Patient) pc.getSelectedItem(), (Doctor) dc.getSelectedItem(),
                    (RoomType) tc.getSelectedItem(), (String) rc.getSelectedItem(), dx.getText().trim());
            Toast.ok(parent, "Admitted to " + a.room + " · bill " + H.billOf(a).id + " opened");
            return true;
        } catch (RuntimeException ex) { Dialogs.error(parent, ex.getMessage()); return false; }
    }

    // -------------------------------------------------------------- discharge
    static boolean discharge(Component parent, Admission a) {
        if (!a.isActive()) { Dialogs.info(parent, "Already discharged", "This patient has already been discharged."); return false; }
        Patient p = H.findPatient(a.patientId);
        Bill b = H.billOf(a);
        LocalDateTime now = LocalDateTime.now();
        int days = H.billedDays(a, now);
        double room = days * a.roomType.rate;
        double due = b.total() + room - b.paid();

        FormDialog f = new FormDialog(parent, "Discharge Patient", p.name + " · " + a.room + " · " + a.roomType.label, "Confirm Discharge");
        String html = "<html><table cellpadding='3' width='420'>"
                + row("Charges so far", Fmt.money(b.total())) + row("Room (" + days + " day" + (days > 1 ? "s" : "") + " × " + Fmt.money(a.roomType.rate) + ")", Fmt.money(room))
                + row("Already paid", "− " + Fmt.money(b.paid()))
                + "<tr><td><b>Balance due</b></td><td align='right'><b><font color='#0b8581'>" + Fmt.money(due) + "</font></b></td></tr></table></html>";
        Widgets.Card info = new Widgets.Card(new BorderLayout(), 12);
        info.setBorder(BorderFactory.createEmptyBorder(10, 14, 14, 14));
        info.add(Widgets.label(html, Font.PLAIN, 13f, Theme.TEXT));
        f.addInfo(info);

        Widgets.Combo<String> mode = f.add("PAYMENT MODE", Widgets.Combo.of(MODES));
        Widgets.Field amt = f.add("AMOUNT RECEIVED (₹)", Widgets.field(10));
        amt.setText(String.format("%.2f", due));
        JTextArea sum = new JTextArea("Patient recovered well. Advised rest, medication as prescribed and follow-up in 7 days.");
        f.addWide("DISCHARGE SUMMARY & ADVICE", Widgets.textArea(sum, 4));
        f.validate(() -> {
            double v;
            try { v = Double.parseDouble(amt.getText().trim()); } catch (NumberFormatException e) { return "Enter a valid amount."; }
            if (v < 0) return "Amount cannot be negative.";
            if (v > due + 0.009) return "Amount exceeds the balance due.";
            if (due - v > 0.009) return "Balance of " + Fmt.money(due - v) + " must be settled before discharge.";
            return sum.getText().trim().isEmpty() ? "Please add a discharge summary." : null;
        });
        if (!f.showDialog()) return false;
        try {
            H.discharge(a, sum.getText().trim(), Double.parseDouble(amt.getText().trim()), (String) mode.getSelectedItem());
            Toast.ok(parent, p.name + " discharged successfully");
            invoice(parent, b);
            return true;
        } catch (RuntimeException ex) { Dialogs.error(parent, ex.getMessage()); return false; }
    }

    static void summary(Component parent, Admission a) {
        Patient p = H.findPatient(a.patientId);
        Doctor d = H.findDoctor(a.doctorId);
        String body = "<html><body style='font-family:SansSerif'>"
                + "<table cellpadding='4'>"
                + row("Patient", p.name + " (" + p.age + " / " + p.gender + ")")
                + row("Doctor", d == null ? "—" : d.name + ", " + d.specialization)
                + row("Room", a.room + " · " + a.roomType.label)
                + row("Admitted", Fmt.dt(a.admittedOn))
                + row("Discharged", a.isActive() ? "Still admitted" : Fmt.dt(a.dischargedOn))
                + row("Diagnosis", esc(a.diagnosis))
                + "</table><hr><b>Summary</b><br>" + (a.dischargeSummary == null ? "<i>Not discharged yet.</i>" : esc(a.dischargeSummary))
                + "</body></html>";
        JEditorPane ep = new JEditorPane("text/html", body);
        ep.setEditable(false);
        ep.setBorder(BorderFactory.createEmptyBorder(6, 6, 6, 6));
        JScrollPane sp = Widgets.scroll(ep);
        sp.setPreferredSize(new Dimension(480, 300));
        sp.setBorder(BorderFactory.createLineBorder(Theme.BORDER));
        FormDialog f = new FormDialog(parent, "Discharge Summary", a.id + " · " + p.name, "Close");
        f.addInfo(sp);
        f.showDialog();
    }

    // ---------------------------------------------------------------- billing
    static boolean addCharge(Component parent, Bill b) {
        FormDialog f = new FormDialog(parent, "Add Charge", "Bill " + b.id + " · medicines, tests, procedures…", "Add Charge");
        Widgets.Field desc = f.addWide("DESCRIPTION", Widgets.field(20));
        Widgets.Field qty = f.add("QUANTITY", Widgets.field(6));
        Widgets.Field price = f.add("UNIT PRICE (₹)", Widgets.field(8));
        qty.setText("1");
        f.validate(() -> {
            if (desc.getText().trim().isEmpty()) return "Description is required.";
            try {
                if (Integer.parseInt(qty.getText().trim()) < 1) return "Quantity must be at least 1.";
                if (Double.parseDouble(price.getText().trim()) < 0) return "Price cannot be negative.";
            } catch (NumberFormatException e) { return "Quantity and price must be numbers."; }
            return null;
        });
        if (!f.showDialog()) return false;
        try {
            H.addCharge(b, desc.getText().trim(), Integer.parseInt(qty.getText().trim()), Double.parseDouble(price.getText().trim()));
            Toast.ok(parent, "Charge added to " + b.id);
            return true;
        } catch (RuntimeException ex) { Dialogs.error(parent, ex.getMessage()); return false; }
    }

    static boolean receivePayment(Component parent, Bill b) {
        if (b.due() <= 0.009) { Dialogs.info(parent, "Nothing to collect", "Bill " + b.id + " is already fully paid."); return false; }
        FormDialog f = new FormDialog(parent, "Receive Payment", "Bill " + b.id + " · outstanding " + Fmt.money(b.due()), "Record Payment");
        Widgets.Field amt = f.add("AMOUNT (₹)", Widgets.field(10));
        amt.setText(String.format("%.2f", b.due()));
        Widgets.Combo<String> mode = f.add("MODE", Widgets.Combo.of(MODES));
        f.validate(() -> {
            try {
                double v = Double.parseDouble(amt.getText().trim());
                if (v <= 0) return "Amount must be greater than zero.";
                if (v - b.due() > 0.009) return "Amount exceeds the outstanding balance.";
            } catch (NumberFormatException e) { return "Enter a valid amount."; }
            return null;
        });
        if (!f.showDialog()) return false;
        try {
            H.pay(b, Double.parseDouble(amt.getText().trim()), (String) mode.getSelectedItem());
            Toast.ok(parent, "Payment recorded");
            return true;
        } catch (RuntimeException ex) { Dialogs.error(parent, ex.getMessage()); return false; }
    }

    // ---------------------------------------------------------------- invoice
    static void invoice(Component parent, Bill b) {
        String html = invoiceHtml(b);
        JEditorPane ep = new JEditorPane("text/html", html);
        ep.setEditable(false);
        JScrollPane sp = Widgets.scroll(ep);
        sp.setPreferredSize(new Dimension(640, 520));
        sp.setBorder(BorderFactory.createLineBorder(Theme.BORDER));

        Window owner = SwingUtilities.getWindowAncestor(parent);
        JDialog dlg = new JDialog(owner, "Invoice " + b.id, Dialog.ModalityType.APPLICATION_MODAL);
        Widgets.Btn export = Widgets.secondary("Export HTML"), print = Widgets.secondary("Print"), close = Widgets.primary("Close");
        export.addActionListener(e -> {
            JFileChooser fc = new JFileChooser();
            fc.setSelectedFile(new java.io.File("Invoice-" + b.id + ".html"));
            if (fc.showSaveDialog(dlg) == JFileChooser.APPROVE_OPTION) {
                try { Files.write(fc.getSelectedFile().toPath(), html.getBytes(StandardCharsets.UTF_8)); Toast.ok(dlg, "Invoice exported"); }
                catch (Exception ex) { Dialogs.error(dlg, ex.getMessage()); }
            }
        });
        print.addActionListener(e -> { try { ep.print(); } catch (Exception ex) { Dialogs.error(dlg, ex.getMessage()); } });
        close.addActionListener(e -> dlg.dispose());
        JPanel btns = Widgets.clear(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        btns.add(export); btns.add(print); btns.add(close);
        JPanel root = new JPanel(new BorderLayout(0, 14));
        root.setBackground(Color.WHITE);
        root.setBorder(BorderFactory.createEmptyBorder(20, 22, 18, 22));
        root.add(Widgets.label("Invoice " + b.id, Font.BOLD, 19f, Theme.TEXT), BorderLayout.NORTH);
        root.add(sp, BorderLayout.CENTER);
        root.add(btns, BorderLayout.SOUTH);
        dlg.setContentPane(root);
        dlg.getRootPane().setDefaultButton(close);
        dlg.pack();
        dlg.setLocationRelativeTo(owner);
        dlg.setVisible(true);
    }

    static String invoiceHtml(Bill b) {
        Admission a = H.findAdmission(b.admissionId);
        Patient p = H.findPatient(a.patientId);
        Doctor d = H.findDoctor(a.doctorId);
        StringBuilder s = new StringBuilder("<html><head><meta charset='UTF-8'></head><body style='font-family:SansSerif;color:#0f172a'>");
        s.append("<table width='100%'><tr><td><font size='6' color='#0b8581'><b>").append(Hospital.NAME).append("</b></font><br>")
                .append("<font color='#64748b'>Pimpri-Chinchwad, Maharashtra · Tel 020-5550-1234</font></td>")
                .append("<td align='right'><font size='5'><b>INVOICE</b></font><br><font color='#64748b'>").append(b.id)
                .append("<br>").append(Fmt.dt(LocalDateTime.now())).append("</font></td></tr></table><hr>");
        s.append("<table width='100%' cellpadding='3'><tr><td valign='top'><font color='#64748b'>BILLED TO</font><br><b>")
                .append(esc(p.name)).append("</b><br>").append(p.age).append(" yrs · ").append(p.gender).append("<br>")
                .append(esc(p.phone)).append("</td><td valign='top'><font color='#64748b'>STAY</font><br>")
                .append(a.room).append(" · ").append(a.roomType.label).append("<br>In: ").append(Fmt.dt(a.admittedOn))
                .append("<br>Out: ").append(a.isActive() ? "Still admitted" : Fmt.dt(a.dischargedOn))
                .append("</td><td valign='top'><font color='#64748b'>DOCTOR</font><br>").append(d == null ? "—" : esc(d.name))
                .append("<br>").append(d == null ? "" : esc(d.specialization)).append("</td></tr></table><br>");
        s.append("<table width='100%' cellpadding='8' cellspacing='0'><tr bgcolor='#f1f5f9'><td><b>Description</b></td>")
                .append("<td align='right'><b>Qty</b></td><td align='right'><b>Rate</b></td><td align='right'><b>Amount</b></td></tr>");
        for (Bill.Item i : b.items)
            s.append("<tr><td>").append(esc(i.description)).append("</td><td align='right'>").append(i.qty)
                    .append("</td><td align='right'>").append(Fmt.money(i.unitPrice)).append("</td><td align='right'>")
                    .append(Fmt.money(i.amount())).append("</td></tr>");
        s.append("</table><hr><table width='100%' cellpadding='4'>")
                .append(sumRow("Total", Fmt.money(b.total()), "#0f172a"));
        for (Bill.Payment pay : b.payments)
            s.append(sumRow("Paid " + Fmt.dt(pay.when) + " (" + pay.mode + ")", "− " + Fmt.money(pay.amount), "#64748b"));
        s.append(sumRow("<b>Balance due</b>", "<b>" + Fmt.money(b.due()) + "</b>", b.due() > 0.009 ? "#ef4444" : "#10b981"))
                .append("</table><br><font color='#64748b' size='2'>Status: <b>").append(b.status())
                .append("</b> · Thank you for choosing ").append(Hospital.NAME).append(". Get well soon!</font></body></html>");
        return s.toString();
    }

    private static String sumRow(String l, String v, String color) {
        return "<tr><td align='right'><font color='" + color + "'>" + l + "</font></td><td align='right' width='140'><font color='" + color + "'>" + v + "</font></td></tr>";
    }
    private static String row(String l, String v) {
        return "<tr><td><font color='#64748b'>" + l + "</font></td><td align='right'>" + v + "</td></tr>";
    }
    private static String esc(String s) {
        return s == null ? "" : s.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;").replace("\n", "<br>");
    }
}
