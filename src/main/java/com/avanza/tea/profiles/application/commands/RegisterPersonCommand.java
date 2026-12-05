package com.avanza.tea.profiles.application.commands;

public class RegisterPersonCommand {
    private String name;
    private String lastname;
    private String documentType;
    private String identity;
    private String email;
    private String phone;

    public RegisterPersonCommand() {}

    public RegisterPersonCommand(String name, String lastname, String documentType, String identity, String email, String phone) {
        this.name = name;
        this.lastname = lastname;
        this.documentType = documentType;
        this.identity = identity;
        this.email = email;
        this.phone = phone;
    }

    public String getDocumentType() {
        return documentType;
    }

    public String getName() {
        return name;
    }

    public String getLastname() {
        return lastname;
    }

    public String getIdentityValue() {
        return identity;
    }

    public String getEmailValue() {
        return email;
    }

    public String getPhoneValue() {
        return phone;
    }
}
