package com.avanza.tea.therapy.domain.model.valueobjects;

public record DurationActivity(String value) {
    public DurationActivity {
        if (value == null || value.trim().isEmpty()) {
            throw new IllegalArgumentException("La duración es obligatoria");
        }
    }
}