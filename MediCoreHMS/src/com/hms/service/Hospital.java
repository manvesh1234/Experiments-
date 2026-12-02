package com.hms.service;

import com.hms.model.*;

import java.io.*;
import java.nio.file.*;
import java.time.*;
import java.util.*;
import java.util.stream.Collectors;

/**
 * Core service: owns all data, enforces business rules and persists to disk.
 * Every mutating method saves immediately, so nothing is lost on exit.
 */
public final class Hospital {
    public static final String NAME = "MediCore Hospital";
    public static final double ADMISSION_FEE = 500;

    private static Hospital instance;
    public static synchronized Hospital get() {
        if (instance == null) instance = new Hospital();
        return instance;
    }

    /** Serializable root object. */
    private static class Data implements Serializable {
        private static final long serialVersionUID = 1L;
        final List<Patient> patients = new ArrayList<>();
        final List<Doctor> doctors = new ArrayList<>();
        final List<Admission> admissions = new ArrayList<>();
        final List<Bill> bills = new ArrayList<>();
        final Map<String, Integer> counters = new HashMap<>();
    }

    private final Path file = Paths.get(System.getProperty("user.home"), ".medicore-hms", "data.bin");
    private Data d;

    private Hospital() {
        load();
        if (d.patients.isEmpty() && d.doctors.isEmpty()) { seed(); }
    }

    // ------------------------------------------------------------ persistence
    private void load() {
        try (ObjectInputStream in = new ObjectInputStream(Files.newInputStream(file))) {
            d = (Data) in.readObject();
        } catch (Exception e) {
            d = new Data();
        }
    }

    public synchronized void save() {
        try {
            Files.createDirectories(file.getParent());
            try (ObjectOutputStream out = new ObjectOutputStream(Files.newOutputStream(file))) {
                out.writeObject(d);
            }
        } catch (IOException e) {
            System.err.println("Could not save data: " + e.getMessage());
        }
    }

    private String next(String prefix) {
        int n = d.counters.merge(prefix, 1, Integer::sum);
        return String.format("%s%03d", prefix, n);
    }

    // ---------------------------------------------------------------- lookups
    public List<Patient> patients()     { return Collections.unmodifiableList(d.patients); }
    public List<Doctor> doctors()       { return Collections.unmodifiableList(d.doctors); }
    public List<Admission> admissions() { return Collections.unmodifiableList(d.admissions); }
    public List<Bill> bills()           { return Collections.unmodifiableList(d.bills); }

    public Patient findPatient(String id) {
        return d.patients.stream().filter(p -> p.id.equals(id)).findFirst().orElse(null);
    }
    public Doctor findDoctor(String id) {
        return d.doctors.stream().filter(p -> p.id.equals(id)).findFirst().orElse(null);
    }
    public Admission findAdmission(String id) {
        return d.admissions.stream().filter(p -> p.id.equals(id)).findFirst().orElse(null);
    }
    public Bill billOf(Admission a) {
        return d.bills.stream().filter(b -> b.admissionId.equals(a.id)).findFirst().orElse(null);
    }
    public Admission activeAdmissionOf(String patientId) {
        return d.admissions.stream().filter(a -> a.isActive() && a.patientId.equals(patientId)).findFirst().orElse(null);
    }

    // --------------------------------------------------------------- patients
    public Patient addPatient(Patient p) {
        p.id = next("P"); d.patients.add(p); save(); return p;
    }
    public void removePatient(Patient p) {
        if (d.admissions.stream().anyMatch(a -> a.patientId.equals(p.id)))
            throw new IllegalStateException("This patient has admission records and cannot be deleted.");
        d.patients.remove(p); save();
    }

    // ---------------------------------------------------------------- doctors
    public Doctor addDoctor(Doctor x) {
        x.id = next("D"); d.doctors.add(x); save(); return x;
    }
    public void removeDoctor(Doctor x) {
        if (d.admissions.stream().anyMatch(a -> a.doctorId.equals(x.id) && a.isActive()))
            throw new IllegalStateException("This doctor is treating admitted patients and cannot be removed.");
        d.doctors.remove(x); save();
    }

    // ------------------------------------------------------------------ rooms
    public Set<String> occupiedRooms() {
        return d.admissions.stream().filter(Admission::isActive).map(a -> a.room).collect(Collectors.toSet());
    }
    public List<String> freeRooms(RoomType t) {
        Set<String> busy = occupiedRooms();
        List<String> out = new ArrayList<>();
        for (int i = 1; i <= t.beds; i++) if (!busy.contains(t.roomName(i))) out.add(t.roomName(i));
        return out;
    }
    public int occupiedBeds(RoomType t) {
        return (int) d.admissions.stream().filter(a -> a.isActive() && a.roomType == t).count();
    }

    // ------------------------------------------------------------- admissions
    public Admission admit(Patient p, Doctor doc, RoomType type, String room, String diagnosis) {
        if (activeAdmissionOf(p.id) != null) throw new IllegalStateException(p.name + " is already admitted.");
        if (!doc.available) throw new IllegalStateException(doc.name + " is not available.");
        if (occupiedRooms().contains(room)) throw new IllegalStateException("Room " + room + " is already occupied.");

        Admission a = new Admission();
        a.id = next("A"); a.patientId = p.id; a.doctorId = doc.id;
        a.roomType = type; a.room = room; a.diagnosis = diagnosis;
        a.admittedOn = LocalDateTime.now();

        Bill b = new Bill();
        b.id = next("B"); b.admissionId = a.id;
        b.items.add(new Bill.Item("Admission & registration fee", 1, ADMISSION_FEE));
        b.items.add(new Bill.Item("Consultation – " + doc.name, 1, doc.fee));

        d.admissions.add(a); d.bills.add(b); save();
        return a;
    }

    /** Whole days billed (minimum 1, partial days round up). */
    public int billedDays(Admission a, LocalDateTime end) {
        long mins = Duration.between(a.admittedOn, end).toMinutes();
        return (int) Math.max(1, Math.ceil(mins / 1440.0));
    }
    public double roomCharge(Admission a, LocalDateTime end) {
        return billedDays(a, end) * a.roomType.rate;
    }

    /** Adds room charges, records the final payment and closes the stay. Dues must be fully settled. */
    public void discharge(Admission a, String summary, double payment, String mode) {
        if (!a.isActive()) throw new IllegalStateException("Patient is already discharged.");
        Bill b = billOf(a);
        LocalDateTime now = LocalDateTime.now();
        int days = billedDays(a, now);
        double finalDue = b.total() + days * a.roomType.rate - b.paid() - payment;
        if (finalDue > 0.009)
            throw new IllegalStateException(String.format("Outstanding balance of %.2f must be settled before discharge.", finalDue));

        b.items.add(new Bill.Item("Room charges – " + a.roomType.label + " (" + a.room + ")", days, a.roomType.rate));
        if (payment > 0) b.payments.add(new Bill.Payment(now, payment, mode));
        a.dischargedOn = now;
        a.dischargeSummary = summary;
        save();
    }

    // ---------------------------------------------------------------- billing
    public void addCharge(Bill b, String description, int qty, double unitPrice) {
        if (!findAdmission(b.admissionId).isActive()) throw new IllegalStateException("This bill is closed (patient discharged).");
        b.items.add(new Bill.Item(description, qty, unitPrice)); save();
    }
    public void pay(Bill b, double amount, String mode) {
        if (amount <= 0) throw new IllegalArgumentException("Amount must be greater than zero.");
        if (amount - b.due() > 0.009) throw new IllegalArgumentException("Amount exceeds the outstanding balance.");
        b.payments.add(new Bill.Payment(LocalDateTime.now(), amount, mode)); save();
    }

    // ------------------------------------------------------------- statistics
    public long admittedNow() { return d.admissions.stream().filter(Admission::isActive).count(); }
    public double revenueCollected() { return d.bills.stream().mapToDouble(Bill::paid).sum(); }
    public double pendingDues() { return d.bills.stream().mapToDouble(Bill::due).sum(); }
    /** Admissions per day for the last 7 days, oldest first. */
    public int[] admissionsLast7Days() {
        int[] out = new int[7];
        LocalDate today = LocalDate.now();
        for (Admission a : d.admissions) {
            long ago = Duration.between(a.admittedOn.toLocalDate().atStartOfDay(), today.atStartOfDay()).toDays();
            if (ago >= 0 && ago < 7) out[6 - (int) ago]++;
        }
        return out;
    }

    // ------------------------------------------------------------------- seed
    private void seed() {
        String[][] docs = {
            {"Dr. Anika Sharma", "Cardiology", "9822001101", "14", "1200"},
            {"Dr. Rahul Menon", "Neurology", "9822001102", "11", "1500"},
            {"Dr. Priya Kulkarni", "Pediatrics", "9822001103", "9", "800"},
            {"Dr. Vikram Joshi", "Orthopedics", "9822001104", "17", "1000"},
            {"Dr. Neha Patil", "General Medicine", "9822001105", "6", "600"},
            {"Dr. Sameer Khan", "Pulmonology", "9822001106", "12", "1100"},
        };
        for (String[] r : docs) addDoctor(new Doctor(r[0], r[1], r[2], Integer.parseInt(r[3]), Double.parseDouble(r[4])));
        d.doctors.get(5).available = false;

        String[][] pts = {
            {"Rohan Deshmukh", "34", "Male", "9890011223", "B+", "Pimpri, Pune"},
            {"Sneha Iyer", "28", "Female", "9890011224", "O+", "Chinchwad, Pune"},
            {"Arjun Kapoor", "62", "Male", "9890011225", "A-", "Akurdi, Pune"},
            {"Meera Nair", "45", "Female", "9890011226", "AB+", "Nigdi, Pune"},
            {"Kabir Singh", "8", "Male", "9890011227", "O-", "Wakad, Pune"},
            {"Ananya Rao", "51", "Female", "9890011228", "B-", "Baner, Pune"},
            {"Vivek Gupta", "39", "Male", "9890011229", "A+", "Hinjewadi, Pune"},
            {"Pooja Bhatt", "24", "Female", "9890011230", "O+", "Kothrud, Pune"},
        };
        for (String[] r : pts) addPatient(new Patient(r[0], Integer.parseInt(r[1]), r[2], r[3], r[4], r[5]));

        LocalDateTime now = LocalDateTime.now();
        // Active stays
        Admission a1 = admit(d.patients.get(2), d.doctors.get(0), RoomType.ICU, "ICU-101", "Acute myocardial infarction");
        a1.admittedOn = now.minusDays(2).minusHours(3);
        Admission a2 = admit(d.patients.get(0), d.doctors.get(3), RoomType.PRIVATE, "P-102", "Fractured tibia – post-op care");
        a2.admittedOn = now.minusDays(1).minusHours(5);
        Admission a3 = admit(d.patients.get(4), d.doctors.get(2), RoomType.SEMI_PRIVATE, "S-103", "Viral pneumonia");
        a3.admittedOn = now.minusHours(9);
        pay(billOf(a1), 1000, "Card");
        pay(billOf(a2), billOf(a2).total(), "UPI");

        // Discharged stays
        Admission a4 = admit(d.patients.get(1), d.doctors.get(4), RoomType.GENERAL, "G-101", "Dengue fever");
        a4.admittedOn = now.minusDays(5);
        Admission a5 = admit(d.patients.get(3), d.doctors.get(1), RoomType.SEMI_PRIVATE, "S-101", "Migraine with aura – observation");
        a5.admittedOn = now.minusDays(4).minusHours(2);
        for (Admission a : new Admission[]{a4, a5}) {
            Bill b = billOf(a);
            double due = b.total() + roomCharge(a, now) - b.paid();
            discharge(a, "Recovered well. Advised rest, hydration and follow-up in 7 days.", due, "Cash");
            a.dischargedOn = now.minusDays(a == a4 ? 1 : 0).minusHours(a == a4 ? 0 : 6);
        }
        save();
    }
}
