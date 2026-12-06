package com.example.medicationdial.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.medicationdial.models.MedicationModels;

public interface MedicationRepository extends JpaRepository<MedicationModels, Long> {

    // MedicationModels.user -> UserModels.userEmail
    List<MedicationModels> findByUser_UserEmail(String userEmail);

    long countByUser_UserEmail(String userEmail); // sidebar'daki ilaç sayısı için

    // UserModels'teki id alanının adı "usersId" (id değil)
    List<MedicationModels> findByUser_UsersId(Long usersId);

    long countByUser_UsersId(Long usersId);
}
