package com.example.medicationdial.controller;

import java.security.Principal;
import java.time.DayOfWeek;
import java.time.LocalTime;
import java.time.format.TextStyle;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;

import com.example.medicationdial.data.DosePlanData;
import com.example.medicationdial.data.MedicationData;
import com.example.medicationdial.enums.IntakeTiming;
import com.example.medicationdial.enums.MedicationColor;
import com.example.medicationdial.enums.MedicationDosageForm;
import com.example.medicationdial.enums.ScheduleType;
import com.example.medicationdial.services.MedicationService;

import jakarta.validation.Valid;

/**
 * "Yeni ilaç ekle" paneli. Panel ayrı bir sayfa değil: pages/home.html'in
 * üstünde sağdan açılır (templates/fragments/medication/add-form.html).
 */
@Controller
public class AddMedicationController {

    private static final Locale TR = Locale.forLanguageTag("tr-TR");

    private final MedicationService medicationService;

    public AddMedicationController(MedicationService medicationService) {
        this.medicationService = medicationService;
    }

    @GetMapping("/addMedications")
    public String getAddMedications(Model model, Principal principal) {
        MedicationData medication = new MedicationData();
        // Formda örnek olarak iki saat hazır gelsin (silinebilir)
        medication.getDoseTimes().addAll(List.of(LocalTime.of(9, 0), LocalTime.of(21, 0)));

        model.addAttribute("medication", medication);
        return openDrawer(model, principal);
    }

    @PostMapping("/addMedications")
    public String postAddMedications(@Valid @ModelAttribute("medication") MedicationData medication,
            BindingResult bindingResult,
            Principal principal,
            Model model) {

        if (bindingResult.hasErrors()) {
            // Paneli hatalarla birlikte tekrar aç; girilen değerler kaybolmasın
            return openDrawer(model, principal);
        }

        medicationService.create(medication, principal.getName());
        return "redirect:/home?medicationAdded";
    }

    /** pages/home.html'i panel açık şekilde gösterir. */
    private String openDrawer(Model model, Principal principal) {
        String username = principal.getName();

        model.addAttribute("activePage", "today");
        // Şu anki doz kartındaki büyük saat (js/clock.js sayfa açıkken günceller)
        model.addAttribute("nowTime", medicationService.now());

        // Panelin arkasındaki "bugünün planı" listesi boş görünmesin.
        // Doz durumları (İçildi/Şimdi/Kaçırıldı/Sırada) serviste hesaplanır;
        // böylece HomeController da aynı sonucu alır.
        List<DosePlanData> plan = medicationService.getTodayPlan(username);
        model.addAttribute("plan", plan);
        // "Now" kartı aynı sayfada (pages/home.html) olduğu için onun verileri de gerekli
        model.addAttribute("currentDose", medicationService.currentDose(plan).orElse(null));
        model.addAttribute("nowTime", medicationService.now());
        model.addAttribute("listMedication", medicationService.getMedicationList(username));
        model.addAttribute("showAddMedication", true);

        // Formdaki seçenekler
        model.addAttribute("dosageForms", MedicationDosageForm.values());
        model.addAttribute("colors", MedicationColor.values());
        model.addAttribute("scheduleTypes", ScheduleType.values());
        model.addAttribute("intakeTimings", IntakeTiming.values());
        model.addAttribute("confirmWindowOptions", List.of(1, 2, 3, 4, 5, 6));
        model.addAttribute("stockWarningOptions", List.of(1, 2, 3, 5, 7, 14));

        // Pzt, Sal, Çar ... (Türkçe kısa gün adları)
        Map<DayOfWeek, String> weekDays = new LinkedHashMap<>();
        for (DayOfWeek day : DayOfWeek.values()) {
            weekDays.put(day, day.getDisplayName(TextStyle.SHORT, TR));
        }
        model.addAttribute("weekDays", weekDays);

        return "pages/home";
    }
}