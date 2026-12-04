package com.example.medicationdial.models;

import java.util.ArrayList;
import java.util.List;

import org.springframework.web.accept.MediaTypeParamApiVersionResolver;

import com.example.medicationdial.enums.UserRole;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.Setter;

@Entity
@Getter
@Setter
@Table(name = "users")
public class UserModel {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "usersid")
    private Long usersId;

    @Column(name = "user_name", length = 50)
    private String userName;

    @Column(name = "user_surname", length = 50)
    private String userSurname;

    @NotBlank
    @Email
    @Column(name = "user_email", nullable = false, unique = true, length = 120)
    private String userEmail;

    // BCrypt hash'i saklanacak — düz şifre değil
    @NotBlank
    @Column(name = "password", nullable = false, length = 100)
    private String password;

    @Enumerated(EnumType.STRING)
    @Column(name = "user_role", nullable = false, length = 20)
    private UserRole userRole = UserRole.USER;

    // Bir kullanıcı → birden fazla ilaç (ara tabloya gerek yok)
    @OneToMany(mappedBy = "user", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<MedicationModel> medications = new ArrayList<>();

    // İlişkinin iki tarafını birlikte bağlar
    public void addMedication(MedicationModel medication) {
        medications.add(medication);
        medication.setUser(this);
    }

    public void removeMedication(MedicationModel medication) {
        medications.remove(medication);
        medication.setUser(null);
    }
}