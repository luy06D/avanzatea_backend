package com.avanza.tea.profiles.domain.model.valueobjets;

import java.time.LocalDate;

public record BirthDate(LocalDate value) {

    public BirthDate{

        if(value == null){
            throw new IllegalArgumentException("La fecha de nacimiento es obligatoria");
        }

        if(value.isAfter(LocalDate.now())) {
            throw new IllegalArgumentException("La fecha de nacimiento no puede ser mayor a la fecha actual");
        }
    }


}
