package com.example.medicationdial.services;

import java.time.LocalDate;
import java.time.LocalTime;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Objects;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.medicationdial.data.MedicationData;
import com.example.medicationdial.data.TodayDose;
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

    /**
     * Kullanıcının bugün alması gereken dozlar, saate göre sıralı.
     * "Gerektiğinde" ilaçlarının sabit saati olmadığı için listede yer almaz.
     */
    @Transactional(readOnly = true)
    public List<TodayDose> getTodayPlan(String userEmail) {
        LocalDate today = LocalDate.now(ZoneId.of("Europe/Istanbul"));
        List<TodayDose> plan = new ArrayList<>();

        for (MedicationModels m : medicationRepository.findByUser_UserEmail(userEmail)) {
            boolean takenToday = switch (m.getScheduleType()) {
                case EVERY_DAY -> true;
                case SPECIFIC_DAYS -> m.getDays().contains(today.getDayOfWeek());
                case AS_NEEDED -> false;
            };
            if (!takenToday) {
                continue;
            }
            for (LocalTime time : m.getDoseTimes()) {
                plan.add(new TodayDose(time, m.getMedicationName(), describe(m, time)));
            }
        }

        plan.sort(Comparator.comparing(TodayDose::time));
        return plan;
    }

    /** Örn. "1 tablet · empty stomach · 10:00–12:00" */
    private String describe(MedicationModels m, LocalTime time) {
        List<String> parts = new ArrayList<>();
        parts.add(m.getDoseAmount() + " " + m.getMedicationForm().getLabelEn().toLowerCase(Locale.ENGLISH));
        if (m.getIntakeTiming() != null) {
            parts.add(m.getIntakeTiming().getLabelEn().toLowerCase(Locale.ENGLISH));
        }
        // Onay aralığı dozun ortada olduğu toplam pencere: 2 saat -> 11:00 için 10:00–12:00
        long halfMinutes = m.getConfirmWindowHours() * 30L;
        parts.add(time.minusMinutes(halfMinutes) + "–" + time.plusMinutes(halfMinutes));
        return String.join(" · ", parts);
    }
}
