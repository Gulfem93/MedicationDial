package com.example.medicationdial.enums;

import java.time.LocalTime;

/**
 * "Bugünün planı" listesindeki bir dozun durumu.
 * Tasarımdaki rozetlere karşılık gelir: İçildi, Şimdi, Kaçırıldı, Sırada.
 */
public enum DoseStatus {
    // rozet yazısı, CSS sınıfı (home.css: planRow.is-*, statusPill--*),
    // satır butonu yazısı, buton stili (home.css: planBtn--*)
    TAKEN("İçildi", "taken", "Geri al", "ghost"),
    NOW("Şimdi", "now", "İçtim", "primary"),
    MISSED("Kaçırıldı", "missed", "Geç içtim", "outline"),
    UPCOMING("Sırada", "next", "Atla", "muted");

    private final String label;
    private final String cssClass;
    private final String actionLabel;
    private final String actionStyle;

    DoseStatus(String label, String cssClass, String actionLabel, String actionStyle) {
        this.label = label;
        this.cssClass = cssClass;
        this.actionLabel = actionLabel;
        this.actionStyle = actionStyle;
    }

    public String getActionLabel() {
        return actionLabel;
    }

    public String getActionStyle() {
        return actionStyle;
    }

    public String getLabel() {
        return label;
    }

    public String getCssClass() {
        return cssClass;
    }

    /**
     * Dozun durumunu hesaplar.
     *
     * Onay aralığı toplam penceredir, doz saati ortadadır
     * (ör. 09:00 ve 2 saat → 08:00-10:00). Formdaki "Onay aralığı" ve planRow
     * alt satırındaki saat aralığı da bu şekilde hesaplanır.
     *
     * @param doseTime    dozun planlanan saati
     * @param windowHours onay aralığı (saat, toplam pencere)
     * @param takenAt     içildiyse saati, içilmediyse null
     * @param now         şu anki saat (Europe/Istanbul)
     */
    public static DoseStatus resolve(LocalTime doseTime, int windowHours, LocalTime takenAt, LocalTime now) {
        if (takenAt != null) {
            return TAKEN;
        }

        // Saniye cinsinden hesapla; gece yarısını aşan aralıklar günün sınırına
        // kırpılır
        // (ör. 23:00 ve 4 saat → 21:00-23:59:59, 01:00'e sarmaz)
        int dose = doseTime.toSecondOfDay();
        int window = windowHours * 3600 / 2; // pencerenin yarısı her iki yana
        int start = Math.max(0, dose - window);
        int end = Math.min(LocalTime.MAX.toSecondOfDay(), dose + window);
        int current = now.toSecondOfDay();

        if (current < start) {
            return UPCOMING;
        }
        if (current <= end) {
            return NOW;
        }
        return MISSED;
    }
}