package com.example.medicationdial.data;

import lombok.Data;

import java.time.DayOfWeek;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.EnumSet;
import java.util.List;
import java.util.Set;

import org.springframework.format.annotation.DateTimeFormat;

import com.example.medicationdial.enums.IntakeTiming;
import com.example.medicationdial.enums.MedicationColor;
import com.example.medicationdial.enums.MedicationDosageForm;
import com.example.medicationdial.enums.ScheduleType;

import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

@Data
public class MedicationData {
    // İlaç adı — "Örn. Tansiyon ilacı"
    @NotBlank(message = "İlaç adını gir")
    @Size(max = 100, message = "İlaç adı en fazla 100 karakter olabilir")
    private String medicationName;

    // Formu — Tablet / Kapsül / Damla / Şurup / Krem
    @NotNull
    private MedicationDosageForm medicationForm = MedicationDosageForm.TABLET;

    // Doz — "1 tablet" (− / + butonları)
    @NotNull
    @Min(1)
    private Integer doseAmount = 1;

    // Renk
    @NotNull
    private MedicationColor color = MedicationColor.TEAL;

    // Ne zaman? — Her gün / Belirli günler / Gerektiğinde
    @NotNull
    private ScheduleType scheduleType = ScheduleType.EVERY_DAY;

    // Saatler — 09:00, 21:00 (+ Saat ekle)
    @DateTimeFormat(pattern = "HH:mm")
    private List<LocalTime> doseTimes = new ArrayList<>();

    // Sadece "Belirli günler" seçiliyse kullanılır
    private Set<DayOfWeek> days = EnumSet.noneOf(DayOfWeek.class);

    // Onay aralığı — saat cinsinden toplam pencere (2 saat varsayılan → 11:00 için
    // 10:00–12:00)
    @NotNull
    @Min(1)
    @Max(6)
    private Integer confirmWindowHours = 2;

    // Nasıl alınır? — isteğe bağlı
    private IntakeTiming intakeTiming;

    // Not (isteğe bağlı) — "Örn. Her iki göze, 5 dk arayla"
    @Size(max = 255)
    private String note;

    // Stok takibi
    private boolean stockTracking = false;

    // Elindeki miktar — "Örn. 30"
    @Min(0)
    private Integer stockQuantity;

    // Uyarı zamanı — "3 gün kala"
    @Min(1)
    @Max(30)
    private Integer stockWarningDays = 3;

    // --- Birbirine bağlı alanların kontrolü ---
    @AssertTrue(message = "En az bir saat eklemelisin")
    public boolean isDoseTimesValid() {
        // Boş bırakılan saat kutuları null gelir; en az bir dolu saat olmalı
        return scheduleType == ScheduleType.AS_NEEDED
                || doseTimes.stream().anyMatch(java.util.Objects::nonNull);
    }

    @AssertTrue(message = "En az bir gün seçmelisin")
    public boolean isDaysValid() {
        return scheduleType != ScheduleType.SPECIFIC_DAYS || !days.isEmpty();
    }

    @AssertTrue(message = "Stok takibi için elindeki miktarı gir")
    public boolean isStockValid() {
        return !stockTracking || stockQuantity != null;
    }
}