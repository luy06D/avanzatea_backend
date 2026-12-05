package com.avanza.tea.iam.application.commands;

import java.util.Locale;

public class LoginUserCommand {
    private final String email;
    private final String password;

    public LoginUserCommand(String email, String password) {
        if (email == null || email.trim().isEmpty()) {
            throw new IllegalArgumentException("El correo electrónico es obligatorio");
        }
        if (password == null || password.trim().isEmpty()) {
            throw new IllegalArgumentException("La contraseña es obligatoria");
        }

        this.email = email.trim().toLowerCase(Locale.ROOT);
        this.password = password;
    }

    public String getEmail() {
        return email;
    }

    public String getPassword() {
        return password;
    }
}
