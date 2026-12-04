package com.example.medicationdial.data;

/**
 * "My medications" kartındaki tek satır.
 *
 * @param name     İlaç adı
 * @param colorCss Renk sınıfı (teal, purple ...) → medItem__icon--{colorCss}
 * @param sub      Alt satır: "09:00, 21:00 · Every day"
 */
public record MedicationListItem(String name, String colorCss, String sub) {
}
