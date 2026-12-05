package com.avanza.tea.profiles.infraestructure.persistence.jpa.mapper;

import com.avanza.tea.profiles.domain.model.aggregates.Specialist;
import com.avanza.tea.profiles.domain.model.enums.SpecialistStatus;
import com.avanza.tea.profiles.domain.model.enums.SpecialistType;
import com.avanza.tea.profiles.domain.model.valueobjets.CollegiateNumber;
import com.avanza.tea.profiles.domain.model.valueobjets.RegistrationDate;
import com.avanza.tea.profiles.infraestructure.persistence.jpa.entities.PersonEntity;
import com.avanza.tea.profiles.infraestructure.persistence.jpa.entities.SpecialistEntity;

import org.springframework.stereotype.Component;

@Component
public class SpecialistMapper {

    public SpecialistEntity toEntity(Specialist specialist){
        SpecialistEntity specialistEntity = new SpecialistEntity();

        specialistEntity.setIdspecialist(specialist.getIdSpecialist());

        PersonEntity personEntity = new PersonEntity();
        personEntity.setIdperson(specialist.getIdPerson());
        specialistEntity.setPerson(personEntity);

        specialistEntity.setSpecialty(specialist.getSpecialty().name());
        specialistEntity.setCollegiateNumber(specialist.getCollegiateNumber().value());
        specialistEntity.setRegistrationDate(specialist.getRegistrationDate().value());
        specialistEntity.setStatus(specialist.getStatus().name());

        return specialistEntity;

    }

    public Specialist toDomain(SpecialistEntity specialistEntity){

        Long idPerson = (specialistEntity.getPerson() != null)
                ? specialistEntity.getPerson().getIdperson()
                : null;

        return new Specialist(
                specialistEntity.getIdspecialist(),
                idPerson,
                SpecialistType.valueOf(specialistEntity.getSpecialty()),
                new CollegiateNumber(specialistEntity.getCollegiateNumber()),
                new RegistrationDate(specialistEntity.getRegistrationDate()),
                SpecialistStatus.valueOf(specialistEntity.getStatus())
        );
    }
}
