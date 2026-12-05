package com.avanza.tea.profiles.interfaces.rest;

import com.avanza.tea.profiles.application.commands.RegisterPersonCommand;
import com.avanza.tea.profiles.application.commands.UpdatePersonCommand;
import com.avanza.tea.profiles.application.dto.PersonResponseDto;
import com.avanza.tea.profiles.application.handlers.commands.RegisterPersonCommandHandler;
import com.avanza.tea.profiles.application.handlers.commands.UpdatePersonCommandHandler;
import com.avanza.tea.profiles.application.handlers.queries.GetAllPersonsQueryHandler;
import com.avanza.tea.profiles.application.handlers.queries.GetPersonByIdQueryHandler;
import com.avanza.tea.profiles.application.queries.GetPersonByIdQuery;
import org.springframework.http.HttpStatus;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/persons")
public class PersonController {

    private final RegisterPersonCommandHandler createPersonCommandHandler;
    private final GetPersonByIdQueryHandler getPersonByIdQueryHandler;
    private final GetAllPersonsQueryHandler getAllPersonsQueryHandler;
    private final UpdatePersonCommandHandler updatePersonCommandHandler;

    public PersonController(RegisterPersonCommandHandler createPersonCommandHandler,
                            GetPersonByIdQueryHandler getPersonByIdQueryHandler,
                            GetAllPersonsQueryHandler getAllPersonsQueryHandler,
                            UpdatePersonCommandHandler updatePersonCommandHandler) {
        this.createPersonCommandHandler = createPersonCommandHandler;
        this.getPersonByIdQueryHandler = getPersonByIdQueryHandler;
        this.getAllPersonsQueryHandler = getAllPersonsQueryHandler;
        this.updatePersonCommandHandler = updatePersonCommandHandler;
    }

    @PostMapping
    public ResponseEntity<PersonResponseDto> createPerson(@RequestBody RegisterPersonCommand command) {
        PersonResponseDto responseDto = createPersonCommandHandler.handle(command);
        return ResponseEntity.status(HttpStatus.CREATED).body(responseDto);
    }

    @GetMapping
    public ResponseEntity<List<PersonResponseDto>> getAllPersons() {
        return ResponseEntity.ok(getAllPersonsQueryHandler.handle());
    }

    @GetMapping("/{idPerson}")
    public ResponseEntity<PersonResponseDto> getPersonById(@PathVariable Long idPerson) {
        return ResponseEntity.of(getPersonByIdQueryHandler.handle(new GetPersonByIdQuery(idPerson)));
    }

    @PutMapping("/{idPerson}")
    public ResponseEntity<PersonResponseDto> updatePerson(@PathVariable Long idPerson,
                                                          @RequestBody UpdatePersonCommand command) {
        return ResponseEntity.of(updatePersonCommandHandler.handle(idPerson, command));
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<String> invalidInput(IllegalArgumentException exception) {
        return ResponseEntity.badRequest().body(exception.getMessage());
    }

    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<String> conflictingData() {
        return ResponseEntity.status(HttpStatus.CONFLICT).body("El documento, correo o teléfono ya está registrado");
    }
}
