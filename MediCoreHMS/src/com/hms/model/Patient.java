package com.hms.model;

import java.io.Serializable;
import java.time.LocalDate;

/** A registered patient. */
public class Patient implements Serializable {
    private static final long serialVersionUID = 1L;
    public String id, name, gender, phone, bloodGroup, address;
    public int age;
    public LocalDate registeredOn = LocalDate.now();

    public Patient() {}

    public Patient(String name, int age, String gender, String phone, String bloodGroup, String address) {
        this.name = name; this.age = age; this.gender = gender;
        this.phone = phone; this.bloodGroup = bloodGroup; this.address = address;
    }

    @Override public String toString() { return id + "  ·  " + name; }
}
