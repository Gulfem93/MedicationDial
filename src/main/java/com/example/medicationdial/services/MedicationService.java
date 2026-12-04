package com.example.medicationdial.services;

import java.time.LocalTime;
import java.util.List;
import java.util.Objects;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.medicationdial.data.MedicationData;
import com.example.medicationdial.enums.ScheduleType;
import com.example.medicationdial.models.MedicationModels;
import com.example.medicationdial.models.UserModels;
import com.example.medicationdial.repository.MedicationRepository;
import com.example.medicationdial.repository.UserRepository;

@Service
public class MedicationService {

    private final MedicationRepository medicationRepository;
    private final UserRepository userRepository;

    public MedicationService(MedicationRepository medicationRepository, UserRepository userRepository) {
        this.medicationRepository = medicationRepository;
        this.userRepository = userRepository;
    }

    /** Formdan gelen ilacı, giriş yapan kullanıcıya bağlayarak kaydeder. */
    @Transactional
    public MedicationModels create(MedicationData data, String userEmail) {
        UserModels user = userRepository.findByUserEmail(userEmail)
                .orElseThrow(() -> new IllegalStateException("Kullanıcı bulunamadı: " + userEmail));

        MedicationModels medication = new MedicationModels();
        medication.setUser(user);
        medication.setMedicationName(data.getMedicationName().trim());
        medication.setMedicationForm(data.getMedicationForm());
        medication.setDoseAmount(data.getDoseAmount());
        medication.setColor(data.getColor());
        medication.setScheduleType(data.getScheduleType());
        medication.setConfirmWindowHours(data.getConfirmWindowHours());
        medication.setIntakeTiming(data.getIntakeTiming());
        medication.setNote(data.getNote() == null || data.getNote().isBlank() ? null : data.getNote().trim());

        // Boş bırakılan saat kutularını at, aynı saati iki kez kaydetme, sırala
        List<LocalTime> times = data.getDoseTimes().stream()
                .filter(Objects::nonNull)
                .distinct()
                .sorted()
                .toList();
        medication.getDoseTimes().addAll(times);

        // Günler sadece "Belirli günler" seçiliyse anlamlı
        if (data.getScheduleType() == ScheduleType.SPECIFIC_DAYS) {
            medication.getDays().addAll(data.getDays());
        }

        // Stok alanları sadece stok takibi açıksa kaydedilir
        medication.setStockTracking(data.isStockTracking());
        if (data.isStockTracking()) {
            medication.setStockQuantity(data.getStockQuantity());
            medication.setStockWarningDays(data.getStockWarningDays());
        }

        return medicationRepository.save(medication);
    }
}
