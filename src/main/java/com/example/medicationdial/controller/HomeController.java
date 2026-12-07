package com.example.medicationdial.controller;

import com.example.medicationdial.data.DosePlanData;
import com.example.medicationdial.services.MedicationService;

import java.security.Principal;
import java.util.List;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class HomeController {

    private final MedicationService medicationService;

    HomeController(MedicationService medicationService) {
        this.medicationService = medicationService;
    }

    @GetMapping({ "/", "/home" })
    public String getHomePage(Model model, Principal principal) {
        // Spring Security'de kullanıcı adı = e-posta (giriş e-postayla yapılıyor)
        String email = principal.getName();

        List<DosePlanData> plan = medicationService.getTodayPlan(email);
        model.addAttribute("plan", plan);
        // "Now" kartı: şu anki ya da sıradaki doz (yoksa null)
        model.addAttribute("currentDose", medicationService.currentDose(plan).orElse(null));
        // fragments/medication/list.html ("My medications" kartı)
        model.addAttribute("listMedication", medicationService.getMedicationList(email));

        // fragments/sidebar.html menüde hangi sayfanın seçili görüneceğini buna göre
        // belirler
        model.addAttribute("activePage", "today");
        // Şu anki doz kartındaki büyük saat (js/clock.js sayfa açıkken günceller)
        model.addAttribute("nowTime", medicationService.now());
        return "pages/home";
    }
}
