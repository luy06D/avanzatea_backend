package com.avanza.tea.profiles.application.handlers.queries;

import com.avanza.tea.profiles.application.dto.PersonResponseDto;
import com.avanza.tea.profiles.domain.repositories.PersonRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class GetAllPersonsQueryHandler {
    private final PersonRepository personRepository;

    public GetAllPersonsQueryHandler(PersonRepository personRepository) {
        this.personRepository = personRepository;
    }

    @Transactional(readOnly = true)
    public List<PersonResponseDto> handle() {
        return personRepository.findAll().stream()
                .map(PersonResponseDto::fromDomain)
                .toList();
    }
}
