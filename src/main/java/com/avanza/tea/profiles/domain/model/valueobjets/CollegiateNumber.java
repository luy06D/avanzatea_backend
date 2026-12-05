package com.avanza.tea.profiles.domain.model.valueobjets;

public record CollegiateNumber(String value) {

    public CollegiateNumber{
        if(value == null || value.trim().isEmpty()){
            throw new IllegalArgumentException("El número de colegiatura no puede ir vacio");
        }

    }

    public static CollegiateNumber forRegistration(String value) {
        CollegiateNumber number = new CollegiateNumber(value);
        if(!value.matches("\\d{3,10}")){
            throw new IllegalArgumentException("El número de colegiatura debe tener  entre 3 y 10 digitos");
        }
        return number;
    }
}
