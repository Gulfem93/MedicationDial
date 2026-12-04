package com.example.medicationdial.enums;

public enum IntakeTiming {
    EMPTY_STOMACH("Aç karnına", "Empty stomach"),
    AFTER_MEAL("Tok karnına", "After meal"),
    WITH_MEAL("Yemekle", "With meal"),
    BEFORE_BED("Yatmadan önce", "Before bed");

    private final String labelTr;
    private final String labelEn;

    IntakeTiming(String labelTr, String labelEn) {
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