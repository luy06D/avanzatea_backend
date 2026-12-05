package com.avanza.tea.profiles.application.dto;

import com.avanza.tea.profiles.domain.model.aggregates.Person;

public record PersonResponseDto(
        Long idPerson,
        String name,
        String lastname,
        String identity,
        String email,
        String phone,
        String documentType
) {
    public PersonResponseDto(Long idPerson, String name, String lastname, String identity, String email, String phone) {
        this(idPerson, name, lastname, identity, email, phone, null);
    }

    public static PersonResponseDto fromDomain(Person person) {
        return new PersonResponseDto(
                person.getIdPerson(),
                person.getName(),
                person.getLastname(),
                person.getIdentity().value(),
                person.getEmail().value(),
                person.getPhone() == null ? null : person.getPhone().value(),
                person.getIdentity().type().name()
        );
    }
}
