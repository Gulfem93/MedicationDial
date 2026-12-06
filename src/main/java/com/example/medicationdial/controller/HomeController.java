package com.example.medicationdial.controller;

import com.example.medicationdial.services.MedicationService;

import java.security.Principal;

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

        model.addAttribute("plan", medicationService.getTodayPlan(email));

        // fragments/sidebar.html menüde hangi sayfanın seçili görüneceğini buna göre
        // belirler
        model.addAttribute("activePage", "today");
        return "pages/home";
    }
}
