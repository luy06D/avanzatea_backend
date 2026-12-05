package com.avanza.tea.therapy.domain.model.valueobjects;

public record NamePictograma(String value) {
    public NamePictograma {
        if (value == null || value.trim().isEmpty()) {
            throw new IllegalArgumentException("El nombre del pictograma no puede estar vacío");
        }
        if (value.length()> 40) {
            throw new IllegalArgumentException("El nombre del pictograma no puede exceder los 40 caracteres");
        }
    }


}
