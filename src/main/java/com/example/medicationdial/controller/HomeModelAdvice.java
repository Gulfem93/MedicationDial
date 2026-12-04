package com.example.medicationdial.controller;

import java.security.Principal;

import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;

import com.example.medicationdial.services.MedicationService;

/**
 * pages/home.html iki controller'dan açılıyor (HomeController ve "Yeni ilaç ekle"
 * paneli için AddMedicationController). İlaç listesini ikisinde de tekrar yazmamak
 * için burada, sadece bu iki controller'a ekliyoruz.
 */
@ControllerAdvice(assignableTypes = { HomeController.class, AddMedicationController.class })
public class HomeModelAdvice {

    private final MedicationService medicationService;

    public HomeModelAdvice(MedicationService medicationService) {
        this.medicationService = medicationService;
    }

    @ModelAttribute
    public void addMedications(Model model, Principal principal) {
        if (principal == null) {
            return;
        }
        // fragments/medication/list.html → "My medications"
        model.addAttribute("medications", medicationService.listForUser(principal.getName()));
        // pages/home.html → "Today's plan"
        model.addAttribute("todayPlan", medicationService.todayPlanForUser(principal.getName()));
    }
}
