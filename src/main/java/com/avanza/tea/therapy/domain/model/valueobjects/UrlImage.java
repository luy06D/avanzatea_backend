package com.avanza.tea.therapy.domain.model.valueobjects;

public record UrlImage(String value) {
    public UrlImage {
        if(value == null || value.trim().isEmpty()){
            throw new IllegalArgumentException("La URL de la imagen es obligatoria");
        }
        // Esto valida que sea un enlace web o una ruta relativa
        if (!value.matches("^(https?://.*|/.*\\.(png|jpg|jpeg|svg|gif))$")) {
            throw new IllegalArgumentException();
        }
    }
}
