package com.avanza.tea.profiles.domain.model.aggregates;

import com.avanza.tea.profiles.domain.model.enums.SpecialistStatus;
import com.avanza.tea.profiles.domain.model.enums.SpecialistType;
import com.avanza.tea.profiles.domain.model.valueobjets.CollegiateNumber;
import com.avanza.tea.profiles.domain.model.valueobjets.RegistrationDate;

import java.time.LocalDate;

public class Specialist {
    private Long idSpecialist;
    private Long idPerson;
    private SpecialistType specialty;
    private CollegiateNumber collegiateNumber;
    private RegistrationDate registrationDate;
    private SpecialistStatus status;

    public Specialist(Long idSpecialist, Long idPerson, SpecialistType specialty, CollegiateNumber collegiateNumber, RegistrationDate registrationDate, SpecialistStatus status) {
        this.idSpecialist = idSpecialist;
        this.idPerson = idPerson;
        this.specialty = specialty;
        this.collegiateNumber = collegiateNumber;
        this.registrationDate = registrationDate;
        this.status = status;
    }

    // Create Specialist
    public static Specialist createNew(Long idPerson, SpecialistType specialty, CollegiateNumber collegiateNumber, SpecialistStatus status){
        return new Specialist(null, idPerson, specialty, collegiateNumber, new RegistrationDate(LocalDate.now()), status);
    }

    // Update Specialist
    public void updatePerson(SpecialistType specialty, CollegiateNumber collegiateNumber, SpecialistStatus status){
        if(specialty == null || collegiateNumber == null || status == null){
            throw  new IllegalArgumentException("Complete los campos obligatorios");
        }

        this.specialty = specialty;
        this.collegiateNumber = collegiateNumber;
        this.status = status;
    }

    public Long getIdSpecialist() {
        return idSpecialist;
    }

    public Long getIdPerson() {
        return idPerson;
    }

    public SpecialistType getSpecialty() {
        return specialty;
    }

    public CollegiateNumber getCollegiateNumber() {
        return collegiateNumber;
    }

    public RegistrationDate getRegistrationDate() {
        return registrationDate;
    }

    public SpecialistStatus getStatus() {
        return status;
    }
}
