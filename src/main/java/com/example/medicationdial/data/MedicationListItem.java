package com.example.medicationdial.data;

/**
 * "My medications" kartının bir satırı (fragments/medication/list.html).
 *
 * @param medicationName ilaç adı
 * @param colorClass     ikon rengi için CSS sınıfı, örn. "medItem__icon--teal"
 * @param sub            alt satır, örn. "09:00, 21:00 · every day"
 */
public record MedicationListItem(String medicationName, String colorClass, String sub) {
}
