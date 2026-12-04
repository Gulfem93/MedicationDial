package com.example.medicationdial.controller;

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
            // Aynı anda iki kayıt gelirse (yarış durumu) buraya düşer
            bindingResult.reject("signup", "Bu e-posta zaten kayıtlı");
            return "auth/signup";
        }

        return "redirect:/login?registered";
    }

}
