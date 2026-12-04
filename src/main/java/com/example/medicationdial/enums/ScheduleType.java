package com.example.medicationdial.enums;

public enum ScheduleType {
    EVERY_DAY("Her gün", "Every day"),
    SPECIFIC_DAYS("Belirli günler", "Specific days"),
    AS_NEEDED("Gerektiğinde", "As needed");

    private final String labelTr;
    private final String labelEn;

    ScheduleType(String labelTr, String labelEn) {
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
