package com.hms.model;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/** An itemised invoice with payments, one per admission. */
public class Bill implements Serializable {
    private static final long serialVersionUID = 1L;

    public static class Item implements Serializable {
        private static final long serialVersionUID = 1L;
        public String description; public int qty; public double unitPrice;
        public Item(String description, int qty, double unitPrice) {
            this.description = description; this.qty = qty; this.unitPrice = unitPrice;
        }
        public double amount() { return qty * unitPrice; }
    }

    public static class Payment implements Serializable {
        private static final long serialVersionUID = 1L;
        public LocalDateTime when; public double amount; public String mode;
        public Payment(LocalDateTime when, double amount, String mode) {
            this.when = when; this.amount = amount; this.mode = mode;
        }
    }

    public String id, admissionId;
    public final List<Item> items = new ArrayList<>();
    public final List<Payment> payments = new ArrayList<>();

    public double total() { return items.stream().mapToDouble(Item::amount).sum(); }
    public double paid()  { return payments.stream().mapToDouble(p -> p.amount).sum(); }
    public double due()   { return Math.max(0, total() - paid()); }
    public String status() {
        if (due() <= 0.009 && total() > 0) return "Paid";
        return paid() > 0 ? "Partial" : "Unpaid";
    }
}
