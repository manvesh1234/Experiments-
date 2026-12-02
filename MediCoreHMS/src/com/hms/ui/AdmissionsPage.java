package com.hms.ui;

import com.hms.model.*;

import javax.swing.*;
import java.util.ArrayList;
import java.util.List;

class AdmissionsPage extends TablePage {
    private final Widgets.Combo<String> filter = Widgets.Combo.of("All", "Admitted", "Discharged");

    AdmissionsPage() {
        super("Admissions", "Admit patients, assign beds and track stays",
                "ID", "Patient", "Doctor", "Ward", "Bed", "Admitted On", "Diagnosis", "Status");
        filters.add(filter);
        filter.addActionListener(e -> refresh());
        Widgets.Btn admit = Widgets.primary("+  Admit Patient"), dis = Widgets.secondary("Discharge"), bill = Widgets.secondary("View Bill");
        admit.addActionListener(e -> { if (Flows.admit(this)) refresh(); });
        dis.addActionListener(e -> {
            String id = needSelection("an admission");
            if (id != null && Flows.discharge(this, h.findAdmission(id))) refresh();
        });
        bill.addActionListener(e -> onOpen(needSelection("an admission")));
        actions.add(bill); actions.add(dis); actions.add(admit);
    }

    @Override protected void onOpen(String id) {
        if (id != null) Flows.invoice(this, h.billOf(h.findAdmission(id)));
    }

    @Override protected List<Object[]> rows() {
        List<Object[]> out = new ArrayList<>();
        String f = (String) filter.getSelectedItem();
        List<Admission> all = new ArrayList<>(h.admissions());
        java.util.Collections.reverse(all);
        for (Admission a : all) {
            if (f != null && !f.equals("All") && !a.status().equals(f)) continue;
            Patient p = h.findPatient(a.patientId);
            Doctor d = h.findDoctor(a.doctorId);
            out.add(new Object[]{a.id, p == null ? "?" : p.name, d == null ? "?" : d.name, a.roomType.label, a.room,
                    a.admittedOn, a.diagnosis, a.status()});
        }
        return out;
    }
}
