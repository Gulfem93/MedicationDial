package com.example.medicationdial.enums;

public enum MedicationDosageForm {
    TABLET("Tablet", "Tablet"),
    CAPSULE("Kapsül", "Capsule"),
    DROPS("Damla", "Drops"),
    SYRUP("Şurup", "Syrup"),
    CREAM("Krem", "Cream");

    private final String labelTr;
    private final String labelEn;

    MedicationDosageForm(String labelTr, String labelEn) {
        this.labelTr = labelTr;
        this.labelEn = labelEn;
    }

    public String getLabelTr() {
        return labelTr;
    }

    public String getLabelEn() {
        return labelEn;
    }
}