package com.hms.ui;

import java.text.NumberFormat;
import java.time.*;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

/** Formatting helpers (₹ with Indian digit grouping, dates). */
public final class Fmt {
    private Fmt() {}
    private static final NumberFormat NF = NumberFormat.getNumberInstance(Locale.forLanguageTag("en-IN"));
    static { NF.setMinimumFractionDigits(2); NF.setMaximumFractionDigits(2); }
    private static final DateTimeFormatter D = DateTimeFormatter.ofPattern("dd MMM yyyy", Locale.ENGLISH);
    private static final DateTimeFormatter DT = DateTimeFormatter.ofPattern("dd MMM yyyy, hh:mm a", Locale.ENGLISH);

    public static synchronized String money(double v) { return "₹" + NF.format(v); }
    public static String date(LocalDate d) { return d == null ? "—" : D.format(d); }
    public static String dt(LocalDateTime d) { return d == null ? "—" : DT.format(d); }
}
