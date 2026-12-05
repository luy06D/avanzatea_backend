package com.avanza.tea.profiles.domain.model.valueobjets;

import java.time.LocalDate;

public record RegistrationDate(LocalDate value) {

    public RegistrationDate{

        if(value == null){
            value = LocalDate.now();
        }
    }
}
