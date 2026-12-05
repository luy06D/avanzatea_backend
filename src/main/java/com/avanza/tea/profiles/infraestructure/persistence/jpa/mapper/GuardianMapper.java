package com.avanza.tea.profiles.infraestructure.persistence.jpa.mapper;

import com.avanza.tea.profiles.domain.model.aggregates.Guardian;
import com.avanza.tea.profiles.domain.model.enums.DocumentType;
import com.avanza.tea.profiles.domain.model.valueobjets.Identity;
import com.avanza.tea.profiles.infraestructure.persistence.jpa.entities.GuardianEntity;
import com.avanza.tea.profiles.infraestructure.persistence.jpa.entities.PersonEntity;
import org.springframework.stereotype.Component;

@Component
public class GuardianMapper {

    //Dominio -> Entidad / guarda en la BD
    public GuardianEntity toEntity(Guardian guardian){
        GuardianEntity guardianEntity = new GuardianEntity();
        guardianEntity.setIdguardian(guardian.getIdGuardian());

        PersonEntity personEntity = new PersonEntity();
        personEntity.setIdperson(guardian.getIdPerson());
        guardianEntity.setPerson(personEntity);

        guardianEntity.setRelationship(guardian.getRelationship());
        guardianEntity.setDni(guardian.getDni().value());
        guardianEntity.setAddress(guardian.getAddress());

        return guardianEntity;
    }

    //Entidad -> Dominio
    public Guardian toDomain(GuardianEntity guardianEntity){
        Long idPerson = (guardianEntity.getPerson() != null)
                ? guardianEntity.getPerson().getIdperson()
                : null;

        Identity dni = new Identity(DocumentType.DNI, guardianEntity.getDni());

        return new Guardian(
                guardianEntity.getIdguardian(),
                idPerson,
                guardianEntity.getRelationship(),
                dni,
                guardianEntity.getAddress()
        );
    }

}
