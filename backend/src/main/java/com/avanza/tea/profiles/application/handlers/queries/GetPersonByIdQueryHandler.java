package com.avanza.tea.profiles.application.handlers.queries;

import com.avanza.tea.profiles.application.dto.PersonResponseDto;
import com.avanza.tea.profiles.application.queries.GetPersonByIdQuery;
import com.avanza.tea.profiles.domain.repositories.PersonRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Service
public class GetPersonByIdQueryHandler {
    private final PersonRepository personRepository;

    public GetPersonByIdQueryHandler(PersonRepository personRepository) {
        this.personRepository = personRepository;
    }

    @Transactional(readOnly = true)
    public Optional<PersonResponseDto> handle(GetPersonByIdQuery query) {
        return personRepository.findById(query.idPerson()).map(PersonResponseDto::fromDomain);
    }
}
