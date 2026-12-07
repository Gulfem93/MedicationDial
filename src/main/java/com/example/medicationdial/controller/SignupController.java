package com.example.medicationdial.controller;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ui.Model;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Controller;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;

import com.example.medicationdial.data.UsersData;
import com.example.medicationdial.services.UserService;

import jakarta.validation.Valid;

@Controller
public class SignupController {
    private static final Logger log = LoggerFactory.getLogger(SignupController.class);

    private final UserService userService;

    public SignupController(UserService userService) {
        this.userService = userService;
    }

    @GetMapping("/signup")
    public String getSignupPage(Model model) {
        model.addAttribute("signupPage", new UsersData());
        return "auth/signup";
    }

    @PostMapping("/signup")
    public String postSignupPage(@Valid @ModelAttribute("signupPage") UsersData usersData,
            BindingResult bindingResult) {
        if (bindingResult.hasErrors()) {
            return "auth/signup";
        }

        try {
            userService.register(usersData);
        } catch (IllegalArgumentException e) {
            bindingResult.reject("signup", e.getMessage());
            return "auth/signup";
        } catch (DataIntegrityViolationException e) {
            // Veritabanı kaydı reddetti. Aynı anda iki kayıt (yarış durumu) olabilir ama
            // tablo yapısındaki bir sorun da olabilir: nedenini log'a yaz, tahmin etme.
            log.warn("Kayıt veritabanına yazılamadı: {}", e.getMostSpecificCause().getMessage());
            bindingResult.reject("signup", "Kayıt yapılamadı, lütfen tekrar deneyin");
            return "auth/signup";
        }

        return "redirect:/login?registered";
    }

}
