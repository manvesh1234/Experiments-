package com.hms.ui;

import com.hms.model.Patient;

import javax.swing.*;
import java.util.ArrayList;
import java.util.List;

class PatientsPage extends TablePage {
    PatientsPage() {
        super("Patients", "Register and manage patient records",
                "ID", "Name", "Age", "Gender", "Phone", "Blood Group", "Registered", "Status");
        Widgets.Btn add = Widgets.primary("+  Register Patient"), edit = Widgets.secondary("Edit"), del = Widgets.danger("Delete");
        add.addActionListener(e -> { if (form(null)) refresh(); });
        edit.addActionListener(e -> onOpen(needSelection("a patient")));
        del.addActionListener(e -> {
            String id = needSelection("a patient");
            if (id == null) return;
            Patient p = h.findPatient(id);
            if (!Dialogs.confirm(this, "Delete patient?", "Remove " + p.name + " from the registry? This cannot be undone.", "Delete", true)) return;
            try { h.removePatient(p); Toast.ok(this, "Patient deleted"); refresh(); }
            catch (RuntimeException ex) { Dialogs.error(this, ex.getMessage()); }
        });
        actions.add(del); actions.add(edit); actions.add(add);
    }

    @Override protected List<Object[]> rows() {
        List<Object[]> out = new ArrayList<>();
        for (Patient p : h.patients())
            out.add(new Object[]{p.id, p.name, p.age, p.gender, p.phone, p.bloodGroup, p.registeredOn,
                    h.activeAdmissionOf(p.id) != null ? "Admitted" : "Outpatient"});
        return out;
    }

    @Override protected void onOpen(String id) {
        if (id != null && form(h.findPatient(id))) refresh();
    }

    private boolean form(Patient existing) {
        boolean isNew = existing == null;
        FormDialog f = new FormDialog(this, isNew ? "Register Patient" : "Edit Patient",
                isNew ? "Create a new patient record" : existing.id + " · update details", isNew ? "Register" : "Save");
        Widgets.Field name = f.addWide("FULL NAME", Widgets.field(20));
        Widgets.Field age = f.add("AGE", Widgets.field(5));
        Widgets.Combo<String> gender = f.add("GENDER", Widgets.Combo.of("Male", "Female", "Other"));
        Widgets.Field phone = f.add("PHONE", Widgets.field(12));
        Widgets.Combo<String> blood = f.add("BLOOD GROUP", Widgets.Combo.of("A+", "A-", "B+", "B-", "AB+", "AB-", "O+", "O-"));
        Widgets.Field addr = f.addWide("ADDRESS", Widgets.field(20));
        if (!isNew) {
            name.setText(existing.name); age.setText(String.valueOf(existing.age)); gender.setSelectedItem(existing.gender);
            phone.setText(existing.phone); blood.setSelectedItem(existing.bloodGroup); addr.setText(existing.address);
        }
        f.validate(() -> {
            if (name.getText().trim().length() < 2) return "Please enter the patient's full name.";
            try { int a = Integer.parseInt(age.getText().trim()); if (a < 0 || a > 120) return "Age must be between 0 and 120."; }
            catch (NumberFormatException e) { return "Age must be a number."; }
            if (!phone.getText().trim().matches("\\d{7,15}")) return "Phone must contain 7–15 digits.";
            return null;
        });
        if (!f.showDialog()) return false;
        Patient p = isNew ? new Patient() : existing;
        p.name = name.getText().trim(); p.age = Integer.parseInt(age.getText().trim()); p.gender = (String) gender.getSelectedItem();
        p.phone = phone.getText().trim(); p.bloodGroup = (String) blood.getSelectedItem(); p.address = addr.getText().trim();
        if (isNew) h.addPatient(p); else h.save();
        Toast.ok(this, isNew ? "Patient " + p.id + " registered" : "Patient updated");
        return true;
    }
}
