package com.avanza.tea.profiles.domain.model.aggregates;

import com.avanza.tea.profiles.domain.model.valueobjets.Identity;

public class Guardian {
    private Long idGuardian;
    private Long idPerson;
    private String relationship;
    private Identity dni;
    private String address;

    public Guardian(Long idGuardian, Long idPerson, String relationship, Identity dni, String address) {
        this.idGuardian = idGuardian;
        this.idPerson = idPerson;
        this.relationship = relationship;
        this.dni = dni;
        this.address = address;
    }

    // Create Guardian (sin ID)
    public static Guardian createNew(Long idPerson, String relationship, Identity dni, String address) {
        if (idPerson == null) {
            throw new IllegalArgumentException("The idperson cannot be empty.");
        }
        return new Guardian(null, idPerson, relationship, dni, address);
    }

    // Update Guardian
    public void updateGuardian(Long idPerson, String relationship, Identity dni, String address) {
        if (idPerson == null || relationship == null || dni == null) {
            throw new IllegalArgumentException("Complete los campos obligatorios");
        }

        this.idPerson = idPerson;
        this.relationship = relationship;
        this.dni = dni;
        this.address = address;
    }

    public Long getIdGuardian() {
        return idGuardian;
    }

    public Long getIdPerson() {
        return idPerson;
    }

    public String getRelationship() {
        return relationship;
    }

    public Identity getDni() {
        return dni;
    }

    public String getAddress() {
        return address;
    }
}
