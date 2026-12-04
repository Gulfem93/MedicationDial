package com.example.medicationdial.data;

/**
 * "Today's plan" listesindeki tek doz.
 *
 * @param time   Doz saati: "09:00"
 * @param name   İlaç adı
 * @param status Satırın durumu: "now", "next" veya "missed" (CSS: is-now, statusPill--now ...)
 * @param sub    Alt satır: "1 tablet · empty stomach · 08:00–10:00"
 */
public record PlanItem(String time, String name, String status, String sub) {

    /** Durum etiketi: "Now", "Up next", "Missed" */
    public String statusLabel() {
        return switch (status) {
            case "now" -> "Now";
            case "missed" -> "Missed";
            default -> "Up next";
        };
    }
}
