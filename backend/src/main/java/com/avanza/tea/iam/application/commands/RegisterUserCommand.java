package com.avanza.tea.iam.application.commands;

public class RegisterUserCommand {
    private final Long idperson;
    private final String username;
    private final String password;
    private final String role;

    public RegisterUserCommand(Long idperson, String username, String password, String role) {
        this.idperson = idperson;
        this.username = username;
        this.password = password;
        this.role = role;
    }

    public Long getIdPerson() {
        return idperson;
    }

    public String getUsername() {
        return username;
    }

    public String getPassword() {
        return password;
    }

    public String getRole() {
        return role;
    }
}
