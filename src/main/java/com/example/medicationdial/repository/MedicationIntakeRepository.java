package com.example.medicationdial.repository;

import java.time.LocalDate;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.example.medicationdial.models.MedicationIntakeModel;

@Repository
public interface MedicationIntakeRepository extends JpaRepository<MedicationIntakeModel, Long> {

    // Kullanıcının bir günkü doz kayıtları (MedicationIntakeModel.scheduledDate)
    List<MedicationIntakeModel> findByMedication_User_UserEmailAndScheduledDate(String userEmail, LocalDate scheduledDate);
}
