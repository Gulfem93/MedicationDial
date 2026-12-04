package com.example.medicationdial.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import com.example.medicationdial.data.UsersData;

@Controller
public class LoginController {

    // POST /login burada yok: SecurityConfig.formLogin o isteği kendisi karşılar.
    @GetMapping("/login")
    public String getLoginPage(Model model) {
        model.addAttribute("loginPage", new UsersData());
        return "auth/login";
    }
}
