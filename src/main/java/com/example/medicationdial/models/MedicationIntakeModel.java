package com.example.medicationdial.models;

import java.time.LocalDateTime;

import com.example.medicationdial.enums.IntakeStatus;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import lombok.Getter;
import lombok.Setter;

@Entity
@Getter
@Setter
@Table(name = "medication_intakes", uniqueConstraints = @UniqueConstraint(columnNames = { "medicationsid",
        "scheduled_at" }))
public class MedicationIntakeModel {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "intakeid")
    private Long intakeId;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "medicationsid", nullable = false)
    private MedicationModel medication;

    // Planlanan doz zamanı (ör. 2026-12-04 08:00)
    @Column(name = "scheduled_at", nullable = false)
    private LocalDateTime scheduledAt;

    // Kullanıcının onayladığı an — onaylamadıysa null
    @Column(name = "taken_at")
    private LocalDateTime takenAt;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 20)
    private IntakeStatus status = IntakeStatus.PENDING;
}