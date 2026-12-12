package com.example.medicationdial.data;

import java.time.LocalTime;

import com.example.medicationdial.enums.DoseStatus;
import com.example.medicationdial.models.MedicationModels;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * "Bugünün planı" listesinin bir satırı (pages/home.html).
 * Bir ilacın bugünkü tek bir dozu: 09:00 ve 21:00 alınan ilaç iki satır olur.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class DosePlanData {
    // Dozun planlanan saati — 09:00
    private LocalTime doseTime;

    // İlaç adı
    private String medicationName;

    // Alt satır — "1 tablet · empty stomach · 08:00–10:00"
    private String sub;

    // Onay aralığı (saat, toplam pencere)
    private int confirmWindowHours;

    // İçildiyse saati; doz kaydı henüz tutulmadığı için şimdilik hep null
    private LocalTime takenAt;

    // İçildi / Şimdi / Kaçırıldı / Sırada — DoseStatus.resolve ile hesaplanır
    private DoseStatus status;

    // Miktar — "2 damla" ("Now" kartı: "Göz damlası · 2 damla")
    private String doseLabel;

    // Onay aralığının başı ve sonu — 10:00 / 12:00 (gün sınırına kırpılmış)
    private LocalTime windowStart;
    private LocalTime windowEnd;
}
