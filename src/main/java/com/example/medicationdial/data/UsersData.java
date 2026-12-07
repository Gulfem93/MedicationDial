package com.example.medicationdial.data;

import com.example.medicationdial.enums.UserRole;

import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class UsersData {
    private String userName;
    private String userSurname;

    @NotBlank(message = "E-posta adresini gir")
    @Email(message = "Geçerli bir e-posta adresi gir")
    private String userEmail;

    @NotBlank(message = "Şifre gir")
    @Size(min = 8, message = "Şifre en az 8 karakter olmalı")
    private String userPassword;

    // Şifre tekrarı: sadece formda kontrol edilir, veritabanına kaydedilmez
    @NotBlank(message = "Şifreni tekrar gir")
    private String reuserpassword;

    private UserRole userRole;

    @AssertTrue(message = "Şifreler aynı değil")
    public boolean isPasswordsMatch() {
        // Boşsa @NotBlank zaten hata verir; burada sadece eşleşmeye bakılır
        return userPassword == null || reuserpassword == null || userPassword.equals(reuserpassword);
    }
}
