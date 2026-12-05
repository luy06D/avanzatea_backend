package com.avanza.tea.profiles.infraestructure.persistence.jpa.mapper;

import com.avanza.tea.profiles.domain.model.aggregates.Person;
import com.avanza.tea.profiles.domain.model.enums.DocumentType;
import com.avanza.tea.profiles.domain.model.valueobjets.Email;
import com.avanza.tea.profiles.domain.model.valueobjets.Identity;
import com.avanza.tea.profiles.domain.model.valueobjets.Phone;
import com.avanza.tea.profiles.infraestructure.persistence.jpa.entities.PersonEntity;
import org.springframework.stereotype.Component;

import java.util.Locale;

@Component
public class PersonMapper {

    public PersonEntity toEntity(Person person){
        PersonEntity personEntity = new PersonEntity();

        personEntity.setIdperson(person.getIdPerson());
        personEntity.setName(person.getName());
        personEntity.setLastname(person.getLastname());

        if (person.getIdentity() != null) {
            personEntity.setDocumentType(person.getIdentity().type().name());
            personEntity.setIdentity(person.getIdentity().value());
        }

        personEntity.setEmail(person.getEmail().value());
        personEntity.setPhone(person.getPhone() == null ? null : person.getPhone().value());

        return personEntity;
    }

    public Person toDomain(PersonEntity personEntity){

        String storedType = personEntity.getDocumentType();
        // Before the document_type column existed, persisted identities were read as DNI.
        DocumentType docType = storedType == null || storedType.isBlank()
                ? DocumentType.DNI
                : DocumentType.valueOf(storedType.strip().toUpperCase(Locale.ROOT));
        Identity identity = new Identity(docType, personEntity.getIdentity());

        return new Person(
                personEntity.getIdperson(),
                personEntity.getName(),
                personEntity.getLastname(),
                docType,
                identity,
                new Email(personEntity.getEmail()),
                personEntity.getPhone() == null ? null : new Phone(personEntity.getPhone())
        );
    }

}
