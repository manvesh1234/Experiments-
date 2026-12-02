package com.hms.model;

/** Ward categories with per-day tariff and bed capacity. */
public enum RoomType {
    GENERAL("General Ward", 1500, "G", 6),
    SEMI_PRIVATE("Semi-Private", 3000, "S", 4),
    PRIVATE("Private Room", 5500, "P", 4),
    ICU("ICU", 12000, "ICU", 3);

    public final String label;
    public final double rate;
    public final String prefix;
    public final int beds;

    RoomType(String label, double rate, String prefix, int beds) {
        this.label = label; this.rate = rate; this.prefix = prefix; this.beds = beds;
    }

    public String roomName(int n) { return prefix + "-" + (100 + n); }

    @Override public String toString() { return label; }
}
