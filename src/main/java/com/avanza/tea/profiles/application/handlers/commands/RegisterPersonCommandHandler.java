package com.avanza.tea.profiles.application.handlers.commands;

import com.avanza.tea.profiles.application.commands.RegisterPersonCommand;
import com.avanza.tea.profiles.application.dto.PersonResponseDto;
import com.avanza.tea.profiles.domain.model.aggregates.Person;
import com.avanza.tea.profiles.domain.model.enums.DocumentType;
import com.avanza.tea.profiles.domain.model.valueobjets.Email;
import com.avanza.tea.profiles.domain.model.valueobjets.Identity;
import com.avanza.tea.profiles.domain.model.valueobjets.Phone;
import com.avanza.tea.profiles.domain.repositories.PersonRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class RegisterPersonCommandHandler {

    private final PersonRepository personRepository;

    public RegisterPersonCommandHandler(PersonRepository personRepository) {
        this.personRepository = personRepository;
    }

    @Transactional
    public PersonResponseDto handle(RegisterPersonCommand command) {
        if (command.getName() == null || command.getName().isBlank()
                || command.getLastname() == null || command.getLastname().isBlank()
                || command.getDocumentType() == null) {
            throw new IllegalArgumentException("Nombre, apellido y tipo de documento son obligatorios");
        }
        DocumentType docTypeEnum = DocumentType.valueOf(command.getDocumentType().toUpperCase(java.util.Locale.ROOT));
        Identity identityObj = new Identity(docTypeEnum, command.getIdentityValue());
        Email emailObj = new Email(command.getEmailValue());
        Phone phoneObj = command.getPhoneValue() == null ? null : new Phone(command.getPhoneValue());

        Person person = Person.createNew(
                command.getName(),
                command.getLastname(),
                docTypeEnum,
                identityObj,
                emailObj,
                phoneObj
        );

        Person savedPerson = personRepository.savePerson(person);

        return PersonResponseDto.fromDomain(savedPerson);
    }

}
