package com.hms.model;

import java.io.Serializable;
import java.time.LocalDateTime;

/** An in-patient stay, from admission through discharge. */
public class Admission implements Serializable {
    private static final long serialVersionUID = 1L;
    public String id, patientId, doctorId, room, diagnosis, dischargeSummary;
    public RoomType roomType;
    public LocalDateTime admittedOn, dischargedOn;

    public boolean isActive() { return dischargedOn == null; }
    public String status() { return isActive() ? "Admitted" : "Discharged"; }
}
