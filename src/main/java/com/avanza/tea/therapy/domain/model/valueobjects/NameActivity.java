package com.avanza.tea.therapy.domain.model.valueobjects;

public record NameActivity(String value) {
    public NameActivity {
        if (value == null || value.trim().isEmpty()) {
            throw new IllegalArgumentException("El nombre de la actividad es obligatorio");
        }
        if (value.length() > 100) {
            throw new IllegalArgumentException("El nombre no puede exceder los 100 caracteres");
        }
    }
}