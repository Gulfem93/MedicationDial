package com.example.medicationdial.controller;

import java.security.Principal;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;

import com.example.medicationdial.data.UsersData;
import com.example.medicationdial.repository.UserRepository;

/**
 * fragments/sidebar.html (sol menü) ve fragments/navbar.html her sayfada aynı kullanıcı bilgisini
 * kullanıyor (user, today, initials, firstName, surnameUpper). Bunları her
 * controller'da tekrar yazmamak için burada, giriş yapmış kullanıcı varsa tüm
 * sayfalara ekliyoruz.
 */
@ControllerAdvice
public class SidebarModelAdvice {

    private static final Locale TR = Locale.forLanguageTag("tr-TR");

    private final UserRepository userRepository;

    public SidebarModelAdvice(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @ModelAttribute
    public void addSidebarUser(Model model, Principal principal) {
        if (principal == null) {
            return; // login / signup sayfaları
        }
        model.addAttribute("today",
                LocalDate.now().format(DateTimeFormatter.ofPattern("d MMMM", Locale.ENGLISH)));

        userRepository.findByUserEmail(principal.getName()).ifPresent(user -> {
            // Şifreyi sayfaya göndermiyoruz
            UsersData userData = new UsersData();
            userData.setUserName(user.getUserName());
            userData.setUserSurname(user.getUserSurname());
            userData.setUserEmail(user.getUserEmail());
            userData.setUserRole(user.getUserRole());
            model.addAttribute("user", userData);

            // Ad veya soyad boşsa substring hata vermesin
            String name = user.getUserName() == null ? "" : user.getUserName().trim();
            String surname = user.getUserSurname() == null ? "" : user.getUserSurname().trim();
            String initials = (name.isEmpty() ? "" : name.substring(0, 1))
                    + (surname.isEmpty() ? "" : surname.substring(0, 1));

            // Türkçe harfler için TR locale: "i" -> "İ", "ı" -> "I"
            model.addAttribute("initials", initials.toUpperCase(TR));
            model.addAttribute("surnameUpper", surname.toUpperCase(TR));
            model.addAttribute("firstName",
                    name.isEmpty() ? "" : name.substring(0, 1).toUpperCase(TR) + name.substring(1));
        });
    }
}
