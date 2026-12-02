package com.hms.ui;

import com.hms.model.*;

import java.util.ArrayList;
import java.util.List;

class BillingPage extends TablePage {
    private final Widgets.Combo<String> filter = Widgets.Combo.of("All bills", "Outstanding", "Paid");

    BillingPage() {
        super("Billing", "Itemised invoices, charges and payments",
                "Bill", "Patient", "Admission", "Total", "Paid", "Due", "Payment Status");
        filters.add(filter);
        filter.addActionListener(e -> refresh());
        Widgets.Btn charge = Widgets.secondary("Add Charge"), pay = Widgets.primary("Receive Payment"), inv = Widgets.secondary("View Invoice");
        charge.addActionListener(e -> {
            String id = needSelection("a bill");
            if (id != null && Flows.addCharge(this, find(id))) refresh();
        });
        pay.addActionListener(e -> {
            String id = needSelection("a bill");
            if (id != null && Flows.receivePayment(this, find(id))) refresh();
        });
        inv.addActionListener(e -> onOpen(needSelection("a bill")));
        actions.add(inv); actions.add(charge); actions.add(pay);
    }

    private Bill find(String id) {
        for (Bill b : h.bills()) if (b.id.equals(id)) return b;
        return null;
    }

    @Override protected void onOpen(String id) {
        if (id != null) Flows.invoice(this, find(id));
    }

    @Override protected List<Object[]> rows() {
        List<Object[]> out = new ArrayList<>();
        String f = (String) filter.getSelectedItem();
        List<Bill> all = new ArrayList<>(h.bills());
        java.util.Collections.reverse(all);
        for (Bill b : all) {
            if ("Outstanding".equals(f) && b.due() <= 0.009) continue;
            if ("Paid".equals(f) && b.due() > 0.009) continue;
            Admission a = h.findAdmission(b.admissionId);
            Patient p = h.findPatient(a.patientId);
            out.add(new Object[]{b.id, p == null ? "?" : p.name, a.id, b.total(), b.paid(), b.due(), b.status()});
        }
        return out;
    }
}
