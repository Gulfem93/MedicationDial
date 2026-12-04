package com.example.medicationdial.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.medicationdial.models.MedicationModel;

public interface MedicationRepository extends JpaRepository<MedicationModel, Long> {

    // Bir kullanıcının tüm ilaçları (en yeni en üstte)
    List<MedicationModel> findByUserUsersIdOrderByCreatedAtDesc(Long usersId);

    // İlaç gerçekten bu kullanıcıya mı ait? Başkasının ilacına erişimi engeller
    Optional<MedicationModel> findByMedicationsIdAndUserUsersId(Long medicationsId, Long usersId);

    long countByUserUsersId(Long usersId);
}