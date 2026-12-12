package com.example.medicationdial.services;

import org.springframework.stereotype.Service;

import com.example.medicationdial.data.DosePlanData;
import com.example.medicationdial.models.MedicationModels;
import com.example.medicationdial.repository.MedicationRepository;

@Service
public class DosePlanService {
    // bugünün planı, doz durumu
    private final MedicationRepository medicationRepository;

    public DosePlanService(MedicationRepository medicationRepository) {
        this.medicationRepository = medicationRepository;
    }

    public String List<dosePlan>(
    DosePlanData dosePlan)
    {
        MedicationModels medicationModels = new MedicationModels();

        dosePlan.setMedicationName(dosePlan.getMedicationName());

    }
}
