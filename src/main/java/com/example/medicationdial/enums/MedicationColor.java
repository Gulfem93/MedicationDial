package com.example.medicationdial.enums;

public enum MedicationColor {
    TEAL("teal"),
    PURPLE("purple"),
    YELLOW("yellow"),
    BLUE("blue"),
    PINK("pink");

    private final String cssClass;

    MedicationColor(String cssClass) {
        this.cssClass = cssClass;
    }

    public String getCssClass() {
        return cssClass;
    }
}