package com.hms.model;

import java.io.Serializable;

/** A doctor on the hospital roster. */
public class Doctor implements Serializable {
    private static final long serialVersionUID = 1L;
    public String id, name, specialization, phone;
    public int experienceYears;
    public double fee;
    public boolean available = true;

    public Doctor() {}

    public Doctor(String name, String specialization, String phone, int experienceYears, double fee) {
        this.name = name; this.specialization = specialization; this.phone = phone;
        this.experienceYears = experienceYears; this.fee = fee;
    }

    @Override public String toString() { return name + "  ·  " + specialization; }
}
