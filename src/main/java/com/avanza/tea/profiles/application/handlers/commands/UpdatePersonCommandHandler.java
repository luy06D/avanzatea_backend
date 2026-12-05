package com.avanza.tea.profiles.application.handlers.commands;

import com.avanza.tea.profiles.application.commands.UpdatePersonCommand;
import com.avanza.tea.profiles.application.dto.PersonResponseDto;
import com.avanza.tea.profiles.domain.model.enums.DocumentType;
import com.avanza.tea.profiles.domain.model.valueobjets.Email;
import com.avanza.tea.profiles.domain.model.valueobjets.Identity;
import com.avanza.tea.profiles.domain.model.valueobjets.Phone;
import com.avanza.tea.profiles.domain.repositories.PersonRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Locale;
import java.util.Optional;

@Service
public class UpdatePersonCommandHandler {
    private final PersonRepository personRepository;

    public UpdatePersonCommandHandler(PersonRepository personRepository) {
        this.personRepository = personRepository;
    }

    @Transactional
    public Optional<PersonResponseDto> handle(Long idPerson, UpdatePersonCommand command) {
        return personRepository.findById(idPerson).map(person -> {
            if (command.documentType() == null) {
                throw new IllegalArgumentException("El tipo de documento es obligatorio");
            }
            DocumentType documentType = DocumentType.valueOf(command.documentType().toUpperCase(Locale.ROOT));
            Identity identity = new Identity(documentType, command.identity());
            person.updatePerson(command.name(), command.lastname(), identity,
                    new Email(command.email()), command.phone() == null ? null : new Phone(command.phone()));
            return PersonResponseDto.fromDomain(personRepository.savePerson(person));
        });
    }
}
