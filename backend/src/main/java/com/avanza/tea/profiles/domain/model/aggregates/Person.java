package com.avanza.tea.profiles.domain.model.aggregates;

import com.avanza.tea.profiles.domain.model.enums.DocumentType;
import com.avanza.tea.profiles.domain.model.valueobjets.Email;
import com.avanza.tea.profiles.domain.model.valueobjets.Identity;
import com.avanza.tea.profiles.domain.model.valueobjets.Phone;

public class Person {
    private Long idPerson;
    private String name;
    private String lastname;
    private DocumentType documentType;
    private Identity identity;
    private Email email;
    private Phone phone;

    public Person(Long idPerson, String name, String lastname, DocumentType documentType, Identity identity, Email email, Phone phone) {
        this.idPerson = idPerson;
        this.name = name;
        this.lastname = lastname;
        this.documentType = documentType;
        this.identity = identity;
        this.email = email;
        this.phone = phone;
    }


    // Create Person
    public static Person createNew(String name , String lastname, DocumentType documentType, Identity identity, Email email, Phone phone ){
        return new Person(null, name, lastname, documentType, identity, email, phone);
    }

    //Update Person
    public void updatePerson(String name , String lastname, Identity identity, Email email, Phone phone){
        if(name == null || lastname == null || identity == null){
            throw new IllegalArgumentException("Complete los campos obligatorios");
        }

        this.name = name;
        this.lastname = lastname;
        this.identity = identity;
        this.documentType = identity.type();
        this.email = email;
        this.phone = phone;
    }

    public Long getIdPerson() {
        return idPerson;
    }

    public String getName() {
        return name;
    }

    public String getLastname() {
        return lastname;
    }

    public Identity getIdentity() {
        return identity;
    }

    public Email getEmail() {
        return email;
    }

    public Phone getPhone() {
        return phone;
    }
}
