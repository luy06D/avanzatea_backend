package com.avanza.tea.therapy.domain.model.valueobjects;

public record GoalTitle(String value) {

    public static final int MAX_LENGTH = 100;

    public GoalTitle {
        if (value == null || value.trim().isEmpty()) {
            throw new IllegalArgumentException("The goal title cannot be empty.");
        }
        value = value.trim();
        if (value.length() > MAX_LENGTH) {
            throw new IllegalArgumentException("The goal title cannot exceed " + MAX_LENGTH + " characters.");
        }
    }
}
