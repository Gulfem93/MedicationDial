package com.example.medicationdial.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.medicationdial.models.MedicationModels;

public interface MedicationRepository extends JpaRepository<MedicationModels, Long> {

}
