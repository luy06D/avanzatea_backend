package com.avanza.tea.profiles.application.commands;

public record UpdatePersonCommand(
        String name,
        String lastname,
        String documentType,
        String identity,
        String email,
        String phone
) {
}
