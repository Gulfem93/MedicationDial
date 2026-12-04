package com.example.medicationdial.enums;

import java.util.Arrays;
import java.util.List;
import java.util.Locale;

public enum UserRole {
    USER("User"),
    ADMIN("Admin");

    private final String label;

    UserRole(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }

    // Kayıt formunda seçilebilen roller; ADMIN sadece admin panelinden verilir
    public static List<UserRole> signupRoles() {
        return List.of(USER);
    }

    public boolean isSignupRole() {
        return signupRoles().contains(this);
    }

    /**
     * Metinden rol bulur: "OWNER", "owner", "ROLE_OWNER" kabul edilir.
     * Bulunamazsa null döner.
     */
    public static UserRole fromValue(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }
        String v = value.trim().toUpperCase(Locale.ROOT);
        if (v.startsWith("ROLE_")) {
            v = v.substring(5);
        }
        String name = v;
        return Arrays.stream(values()).filter(r -> r.name().equals(name)).findFirst().orElse(null);
    }
}
