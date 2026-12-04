package com.example.medicationdial.enums;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum IntakeStatus {

    PENDING("Bekliyor"), // Saati geldi, onay bekleniyor
    TAKEN("Alındı"), // Kullanıcı "Aldım" dedi
    MISSED("Kaçırıldı"), // Onay aralığı doldu, alınmadı
    SKIPPED("Atlandı"); // Kullanıcı bilerek atladı

    private final String label;

    /** Durum kesinleşti mi? Kesinleşen kayıt bir daha değişmez. */
    public boolean isFinal() {
        return this != PENDING;
    }

    /** Stoktan düşülmeli mi? Sadece gerçekten alınan doz stoğu azaltır. */
    public boolean consumesStock() {
        return this == TAKEN;
    }

    /** Uyum (adherence) hesabında "başarılı" sayılır mı? */
    public boolean isSuccessful() {
        return this == TAKEN;
    }

    /** Bu durumdan hedef duruma geçilebilir mi? */
    public boolean canTransitionTo(IntakeStatus target) {
        return this == PENDING && target != PENDING;
    }
}