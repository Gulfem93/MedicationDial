package com.example.medicationdial.models;

import java.time.DayOfWeek;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import org.hibernate.annotations.CreationTimestamp;

import com.example.medicationdial.enums.IntakeTiming;
import com.example.medicationdial.enums.MedicationColor;
import com.example.medicationdial.enums.MedicationDosageForm;
import com.example.medicationdial.enums.ScheduleType;

import jakarta.persistence.CollectionTable;
import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OrderBy;
import jakarta.persistence.Table;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

@Entity
@Getter
@Setter
@Table(name = "medications")
public class MedicationModel {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "medicationsid")
    private Long medicationsId;

    // İlacın sahibi olan kullanıcı (çok ilaç → bir kullanıcı)
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "usersid", nullable = false)
    private UserModel user;

    // İlaç adı — "Örn. Tansiyon ilacı"
    @NotBlank
    @Column(name = "medication_name", nullable = false, length = 100)
    private String medicationName;

    // Formu — Tablet / Kapsül / Damla / Şurup / Krem
    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(name = "medication_form", nullable = false, length = 20)
    private MedicationDosageForm medicationForm;

    // Doz — "1 tablet"
    @NotNull
    @Min(1)
    @Column(name = "dose_amount", nullable = false)
    private Integer doseAmount;

    // Renk
    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(name = "color", nullable = false, length = 20)
    private MedicationColor color;

    // Ne zaman? — Her gün / Belirli günler / Gerektiğinde
    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(name = "schedule_type", nullable = false, length = 20)
    private ScheduleType scheduleType;

    // Saatler — ayrı tabloda tutulur: medication_dose_times
    @ElementCollection
    @CollectionTable(name = "medication_dose_times", joinColumns = @JoinColumn(name = "medicationsid"))
    @Column(name = "dose_time", nullable = false)
    @OrderBy
    private List<LocalTime> doseTimes = new ArrayList<>();

    // Belirli günler — ayrı tabloda tutulur: medication_days
    @ElementCollection
    @CollectionTable(name = "medication_days", joinColumns = @JoinColumn(name = "medicationsid"))
    @Enumerated(EnumType.STRING)
    @Column(name = "day_of_week", nullable = false, length = 10)
    private Set<DayOfWeek> days = new HashSet<>();

    // Onay aralığı (saat)
    @NotNull
    @Min(1)
    @Column(name = "confirm_window_hours", nullable = false)
    private Integer confirmWindowHours;

    // Nasıl alınır? — isteğe bağlı
    @Enumerated(EnumType.STRING)
    @Column(name = "intake_timing", length = 20)
    private IntakeTiming intakeTiming;

    // Not — isteğe bağlı
    @Column(name = "note", length = 255)
    private String note;

    // Stok takibi
    @Column(name = "stock_tracking", nullable = false)
    private boolean stockTracking;

    @Column(name = "stock_quantity")
    private Integer stockQuantity;

    @Column(name = "stock_warning_days")
    private Integer stockWarningDays;

    // Kayıt tarihi — otomatik dolar
    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;
}