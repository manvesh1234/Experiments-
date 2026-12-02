package com.hms.ui;

import com.hms.model.Doctor;

import java.util.ArrayList;
import java.util.List;

class DoctorsPage extends TablePage {
    DoctorsPage() {
        super("Doctors", "Manage the medical staff roster",
                "ID", "Name", "Specialization", "Phone", "Experience", "Consult Fee", "Status");
        Widgets.Btn add = Widgets.primary("+  Add Doctor"), edit = Widgets.secondary("Edit"),
                toggle = Widgets.secondary("Toggle Availability"), del = Widgets.danger("Delete");
        add.addActionListener(e -> { if (form(null)) refresh(); });
        edit.addActionListener(e -> onOpen(needSelection("a doctor")));
        toggle.addActionListener(e -> {
            String id = needSelection("a doctor");
            if (id == null) return;
            Doctor d = h.findDoctor(id);
            d.available = !d.available; h.save(); refresh();
            Toast.ok(this, d.name + (d.available ? " is now available" : " marked on leave"));
        });
        del.addActionListener(e -> {
            String id = needSelection("a doctor");
            if (id == null) return;
            Doctor d = h.findDoctor(id);
            if (!Dialogs.confirm(this, "Remove doctor?", "Remove " + d.name + " from the roster?", "Remove", true)) return;
            try { h.removeDoctor(d); Toast.ok(this, "Doctor removed"); refresh(); }
            catch (RuntimeException ex) { Dialogs.error(this, ex.getMessage()); }
        });
        actions.add(del); actions.add(toggle); actions.add(edit); actions.add(add);
    }

    @Override protected List<Object[]> rows() {
        List<Object[]> out = new ArrayList<>();
        for (Doctor d : h.doctors())
            out.add(new Object[]{d.id, d.name, d.specialization, d.phone, d.experienceYears + " yrs", d.fee,
                    d.available ? "Available" : "On Leave"});
        return out;
    }

    @Override protected void onOpen(String id) {
        if (id != null && form(h.findDoctor(id))) refresh();
    }

    private boolean form(Doctor ex) {
        boolean isNew = ex == null;
        FormDialog f = new FormDialog(this, isNew ? "Add Doctor" : "Edit Doctor",
                isNew ? "Add a doctor to the roster" : ex.id + " · update details", isNew ? "Add Doctor" : "Save");
        Widgets.Field name = f.addWide("FULL NAME", Widgets.field(20));
        Widgets.Combo<String> spec = f.add("SPECIALIZATION", Widgets.Combo.of("Cardiology", "Neurology", "Pediatrics",
                "Orthopedics", "General Medicine", "Pulmonology", "Gynecology", "Dermatology", "Oncology", "Surgery"));
        Widgets.Field phone = f.add("PHONE", Widgets.field(12));
        Widgets.Field exp = f.add("EXPERIENCE (YEARS)", Widgets.field(5));
        Widgets.Field fee = f.add("CONSULTATION FEE (₹)", Widgets.field(8));
        if (!isNew) {
            name.setText(ex.name); spec.setSelectedItem(ex.specialization); phone.setText(ex.phone);
            exp.setText(String.valueOf(ex.experienceYears)); fee.setText(String.valueOf((long) ex.fee));
        }
        f.validate(() -> {
            if (name.getText().trim().length() < 2) return "Please enter the doctor's name.";
            if (!phone.getText().trim().matches("\\d{7,15}")) return "Phone must contain 7–15 digits.";
            try {
                if (Integer.parseInt(exp.getText().trim()) < 0) return "Experience cannot be negative.";
                if (Double.parseDouble(fee.getText().trim()) < 0) return "Fee cannot be negative.";
            } catch (NumberFormatException e) { return "Experience and fee must be numbers."; }
            return null;
        });
        if (!f.showDialog()) return false;
        Doctor d = isNew ? new Doctor() : ex;
        d.name = name.getText().trim(); d.specialization = (String) spec.getSelectedItem(); d.phone = phone.getText().trim();
        d.experienceYears = Integer.parseInt(exp.getText().trim()); d.fee = Double.parseDouble(fee.getText().trim());
        if (isNew) h.addDoctor(d); else h.save();
        Toast.ok(this, isNew ? d.name + " added" : "Doctor updated");
        return true;
    }
}
