package com.example.medicationdial.controller;

import java.security.Principal;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class HomeController {
    @GetMapping({ "/", "/home" })
    public String getHomePage(Model model, Principal principal) {
        // "Bugünün planı" listesi (pages/home.html -> .planList)
        return "pages/home";
    }
}
