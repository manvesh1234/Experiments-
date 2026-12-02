package com.hms.ui;

import com.hms.model.*;

import java.util.ArrayList;
import java.util.List;

class DischargePage extends TablePage {
    private final Widgets.Combo<String> filter = Widgets.Combo.of("Ready for discharge", "Discharged", "All");

    DischargePage() {
        super("Discharge", "Process discharges and review summaries",
                "ID", "Patient", "Doctor", "Bed", "Admitted On", "Discharged On", "Balance Due", "Status");
        filters.add(filter);
        filter.addActionListener(e -> refresh());
        Widgets.Btn go = Widgets.primary("Process Discharge"), view = Widgets.secondary("View Summary");
        go.addActionListener(e -> {
            String id = needSelection("an admitted patient");
            if (id != null && Flows.discharge(this, h.findAdmission(id))) refresh();
        });
        view.addActionListener(e -> onOpen(needSelection("a record")));
        actions.add(view); actions.add(go);
    }

    @Override protected void onOpen(String id) {
        if (id != null) Flows.summary(this, h.findAdmission(id));
    }

    @Override protected List<Object[]> rows() {
        List<Object[]> out = new ArrayList<>();
        String f = (String) filter.getSelectedItem();
        List<Admission> all = new ArrayList<>(h.admissions());
        java.util.Collections.reverse(all);
        for (Admission a : all) {
            if ("Ready for discharge".equals(f) && !a.isActive()) continue;
            if ("Discharged".equals(f) && a.isActive()) continue;
            Patient p = h.findPatient(a.patientId);
            Doctor d = h.findDoctor(a.doctorId);
            out.add(new Object[]{a.id, p == null ? "?" : p.name, d == null ? "?" : d.name, a.room, a.admittedOn,
                    a.dischargedOn, h.billOf(a).due(), a.status()});
        }
        return out;
    }
}
