package com.example.medicationdial.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class HomeController {

    @GetMapping({ "/", "/home" })
    public String getHomePage(Model model) {
        // fragments/sidebar.html menüde hangi sayfanın seçili görüneceğini buna göre belirler
        model.addAttribute("activePage", "today");
        // user, today, initials, firstName, surnameUpper -> SidebarModelAdvice ekler
        return "pages/home";
    }
}
