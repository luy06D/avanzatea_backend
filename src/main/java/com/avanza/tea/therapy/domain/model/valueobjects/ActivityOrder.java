package com.avanza.tea.therapy.domain.model.valueobjects;

// Posicion de una actividad dentro de la rutina (1, 2, 3...)
public record ActivityOrder(int value) {

    public ActivityOrder {
        if (value <= 0) {
            throw new IllegalArgumentException("The order must be greater than 0.");
        }
    }
}
