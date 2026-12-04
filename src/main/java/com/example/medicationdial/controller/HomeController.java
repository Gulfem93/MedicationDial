package com.example.medicationdial.controller;

import java.time.LocalTime;
import java.time.ZoneId;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class HomeController {

    @GetMapping({ "/", "/home" })
    public String getHomePage(Model model) {
        // fragments/sidebar.html menüde hangi sayfanın seçili görüneceğini buna göre
        // belirler
        model.addAttribute("activePage", "today");
        model.addAttribute("now", LocalTime.now(ZoneId.of("Europe/Istanbul")));
        // user, today, initials, firstName, surnameUpper -> SidebarModelAdvice ekler
        return "pages/home";
    }
}
