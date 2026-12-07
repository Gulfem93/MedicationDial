package com.example.medicationdial.services;

import java.time.LocalDate;
import java.time.LocalTime;
import java.time.ZoneId;
import java.time.format.TextStyle;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.Optional;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.medicationdial.data.DosePlanData;
import com.example.medicationdial.data.MedicationData;
import com.example.medicationdial.data.MedicationListItem;
import com.example.medicationdial.enums.DoseStatus;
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

    /** Uygulamanın saat dilimindeki şimdiki saat (dakika hassasiyetinde). */
    public LocalTime now() {
        return LocalTime.now(ZoneId.of("Europe/Istanbul")).withSecond(0).withNano(0);
    }

    /**
     * Kullanıcının bugün alması gereken dozlar, saate göre sıralı.
     * "Gerektiğinde" ilaçlarının sabit saati olmadığı için listede yer almaz.
     */
    @Transactional(readOnly = true)
    public List<DosePlanData> getTodayPlan(String userEmail) {
        ZoneId zone = ZoneId.of("Europe/Istanbul");
        LocalDate today = LocalDate.now(zone);
        LocalTime now = LocalTime.now(zone);
        List<DosePlanData> plan = new ArrayList<>();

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
                int window = m.getConfirmWindowHours() == null ? 0 : m.getConfirmWindowHours();
                LocalTime takenAt = null; // doz kaydı henüz tutulmuyor
                DoseStatus status = DoseStatus.resolve(time, window, takenAt, now);
                plan.add(new DosePlanData(time, m.getMedicationName(), describe(m, time, status, takenAt),
                        window, takenAt, status, doseLabel(m), windowStart(time, window), windowEnd(time, window)));
            }
        }

        plan.sort(Comparator.comparing(DosePlanData::getDoseTime));
        return plan;
    }

    /**
     * "Now" kartında gösterilecek doz: onay aralığı şu an açık olan ilk doz,
     * yoksa bugün sıradaki ilk doz. İkisi de yoksa boş.
     */
    public Optional<DosePlanData> currentDose(List<DosePlanData> plan) {
        return plan.stream().filter(d -> d.getStatus() == DoseStatus.NOW).findFirst()
                .or(() -> plan.stream().filter(d -> d.getStatus() == DoseStatus.UPCOMING).findFirst());
    }

    /** "My medications" kartı: kullanıcının tüm ilaçları, eklenme sırasına göre. */
    @Transactional(readOnly = true)
    public List<MedicationListItem> getMedicationList(String userEmail) {
        return medicationRepository.findByUser_UserEmail(userEmail).stream()
                .sorted(Comparator.comparing(MedicationModels::getMedicationsId))
                .map(m -> new MedicationListItem(
                        m.getMedicationName(),
                        "medItem__icon--" + m.getColor().getCssClass(),
                        listSub(m)))
                .toList();
    }

    /** Örn. "09:00, 21:00 · every day", "14:00 · Mon, Wed, Fri", "as needed" */
    private String listSub(MedicationModels m) {
        String times = m.getDoseTimes().stream()
                .sorted()
                .map(LocalTime::toString) // 09:00
                .collect(Collectors.joining(", "));

        String when = switch (m.getScheduleType()) {
            case EVERY_DAY -> "every day";
            case AS_NEEDED -> "as needed";
            case SPECIFIC_DAYS -> m.getDays().stream()
                    .sorted() // Pazartesi'den başlayarak
                    .map(d -> d.getDisplayName(TextStyle.SHORT, Locale.ENGLISH))
                    .collect(Collectors.joining(", "));
        };

        return times.isEmpty() ? when : times + " · " + when;
    }

    /**
     * planRow alt satırı, duruma göre:
     * Sırada / Şimdi : "2 damla · 10:00–12:00"
     * İçildi         : "1 kapsül · aç karnına · 07:34'te içildi"
     * Kaçırıldı      : "1 tablet · aralık 10:00'da bitti"
     */
    private String describe(MedicationModels m, LocalTime time, DoseStatus status, LocalTime takenAt) {
        List<String> parts = new ArrayList<>();
        parts.add(doseLabel(m));
        if (m.getIntakeTiming() != null) {
            parts.add(m.getIntakeTiming().getLabelTr().toLowerCase(TR));
        }

        int window = m.getConfirmWindowHours() == null ? 0 : m.getConfirmWindowHours();
        LocalTime start = windowStart(time, window);
        LocalTime end = windowEnd(time, window);

        switch (status) {
            case TAKEN -> parts.add(withLocative(takenAt) + " içildi");
            case MISSED -> parts.add("aralık " + withLocative(end) + " bitti");
            default -> parts.add(start + "–" + end);
        }
        return String.join(" · ", parts);
    }

    private static final Locale TR = Locale.forLanguageTag("tr");

    /** Örn. "2 damla", "1 tablet" */
    private String doseLabel(MedicationModels m) {
        return m.getDoseAmount() + " " + m.getMedicationForm().getLabelTr().toLowerCase(TR);
    }

    /*
     * Onay aralığı dozun ortada olduğu toplam pencere: 2 saat -> 11:00 için
     * 10:00–12:00. DoseStatus.resolve ile aynı şekilde gün sınırına kırpılır
     * (gece yarısını aşıp ertesi güne sarmaz).
     */
    private static LocalTime windowStart(LocalTime time, int windowHours) {
        int minutes = time.toSecondOfDay() / 60 - windowHours * 30;
        return minutes <= 0 ? LocalTime.MIN : LocalTime.of(minutes / 60, minutes % 60);
    }

    private static LocalTime windowEnd(LocalTime time, int windowHours) {
        int minutes = time.toSecondOfDay() / 60 + windowHours * 30;
        return minutes >= 24 * 60 ? LocalTime.of(23, 59) : LocalTime.of(minutes / 60, minutes % 60);
    }

    /** Saate Türkçe bulunma eki ekler: 10:00'da, 12:00'de, 07:34'te, 09:40'ta */
    private static String withLocative(LocalTime t) {
        String hhmm = t.withSecond(0).withNano(0).toString();
        // Okunuşta son söylenen sayı: dakika 0 ise saat, değilse dakika
        int n = t.getMinute() == 0 ? t.getHour() : t.getMinute();
        String suffix;
        if (n == 0) {
            suffix = "da"; // sıfır
        } else if (n % 10 != 0) {
            // bir iki üç dört beş altı yedi sekiz dokuz
            suffix = new String[] { "", "de", "de", "te", "te", "te", "da", "de", "de", "da" }[n % 10];
        } else {
            // on yirmi otuz kırk elli
            suffix = new String[] { "", "da", "de", "da", "ta", "de" }[n / 10];
        }
        return hhmm + "'" + suffix;
    }
}
