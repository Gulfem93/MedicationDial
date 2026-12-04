package com.example.medicationdial.services;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.time.format.TextStyle;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.medicationdial.data.MedicationData;
import com.example.medicationdial.data.MedicationListItem;
import com.example.medicationdial.data.PlanItem;
import com.example.medicationdial.enums.ScheduleType;
import com.example.medicationdial.models.MedicationModel;
import com.example.medicationdial.models.UserModel;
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

    /** Giriş yapan kullanıcının tüm ilaçları (en yeni en üstte). */
    @Transactional(readOnly = true)
    public List<MedicationModel> findAllForUser(String userEmail) {
        UserModel user = userRepository.findByUserEmail(userEmail)
                .orElseThrow(() -> new IllegalStateException("Kullanıcı bulunamadı: " + userEmail));
        return medicationRepository.findByUserUsersIdOrderByCreatedAtDesc(user.getUsersId());
    }

    /** "My medications" kartı için: her ilaç tek satır. */
    @Transactional(readOnly = true)
    public List<MedicationListItem> listForUser(String userEmail) {
        return findAllForUser(userEmail).stream()
                .map(m -> new MedicationListItem(
                        m.getMedicationName(),
                        m.getColor().getCssClass(),
                        joinParts(formatTimes(m.getDoseTimes()), formatSchedule(m))))
                .toList();
    }

    /**
     * "Today's plan" için: bugün alınacak tüm dozlar, saate göre sıralı.
     * Her ilacın her saati ayrı bir satırdır (09:00 ve 21:00 → iki satır).
     */
    @Transactional(readOnly = true)
    public List<PlanItem> todayPlanForUser(String userEmail) {
        LocalDate today = LocalDate.now();
        LocalTime now = LocalTime.now();
        List<PlanItem> plan = new ArrayList<>();

        for (MedicationModel m : findAllForUser(userEmail)) {
            if (!isScheduledOn(m, today.getDayOfWeek())) {
                continue;
            }
            // Onay aralığı dozun etrafında toplam pencere: 2 saat → 11:00 için 10:00–12:00
            long halfWindowMinutes = m.getConfirmWindowHours() * 30L;

            for (LocalTime time : m.getDoseTimes()) {
                LocalTime start = time.minusMinutes(halfWindowMinutes);
                LocalTime end = time.plusMinutes(halfWindowMinutes);

                // Not: henüz "aldım" kaydı (MedicationIntakeModel) tutulmadığı için
                // durum sadece saate göre hesaplanıyor.
                String status;
                if (now.isBefore(start)) {
                    status = "next";
                } else if (now.isAfter(end)) {
                    status = "missed";
                } else {
                    status = "now";
                }

                String sub = joinParts(
                        formatDose(m),
                        m.getIntakeTiming() == null ? null : m.getIntakeTiming().getLabelEn().toLowerCase(Locale.ENGLISH),
                        start.format(HH_MM) + "–" + end.format(HH_MM));

                plan.add(new PlanItem(time.format(HH_MM), m.getMedicationName(), status, sub));
            }
        }

        plan.sort(Comparator.comparing(PlanItem::time));
        return plan;
    }

    private static final DateTimeFormatter HH_MM = DateTimeFormatter.ofPattern("HH:mm");

    private static boolean isScheduledOn(MedicationModel m, DayOfWeek day) {
        return switch (m.getScheduleType()) {
            case EVERY_DAY -> true;
            case SPECIFIC_DAYS -> m.getDays().contains(day);
            case AS_NEEDED -> false; // saati yok, plana girmez
        };
    }

    /** "09:00, 21:00" */
    private static String formatTimes(List<LocalTime> times) {
        return times.stream().sorted().map(t -> t.format(HH_MM)).collect(Collectors.joining(", "));
    }

    /** "Every day" / "Mon, Wed, Fri" / "As needed" */
    private static String formatSchedule(MedicationModel m) {
        if (m.getScheduleType() == ScheduleType.SPECIFIC_DAYS) {
            return m.getDays().stream()
                    .sorted()
                    .map(d -> d.getDisplayName(TextStyle.SHORT, Locale.ENGLISH))
                    .collect(Collectors.joining(", "));
        }
        return m.getScheduleType().getLabelEn();
    }

    /** "1 tablet", "2 drops", "1 syrup" */
    private static String formatDose(MedicationModel m) {
        int amount = m.getDoseAmount();
        String unit = switch (m.getMedicationForm()) {
            case TABLET -> amount == 1 ? "tablet" : "tablets";
            case CAPSULE -> amount == 1 ? "capsule" : "capsules";
            case DROPS -> amount == 1 ? "drop" : "drops";
            default -> m.getMedicationForm().getLabelEn().toLowerCase(Locale.ENGLISH);
        };
        return amount + " " + unit;
    }

    /** Boş olmayan parçaları " · " ile birleştirir. */
    private static String joinParts(String... parts) {
        return Arrays.stream(parts)
                .filter(p -> p != null && !p.isBlank())
                .collect(Collectors.joining(" · "));
    }

    /** Formdan gelen ilacı, giriş yapan kullanıcıya bağlayarak kaydeder. */
    @Transactional
    public MedicationModel create(MedicationData data, String userEmail) {
        UserModel user = userRepository.findByUserEmail(userEmail)
                .orElseThrow(() -> new IllegalStateException("Kullanıcı bulunamadı: " + userEmail));

        MedicationModel medication = new MedicationModel();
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
