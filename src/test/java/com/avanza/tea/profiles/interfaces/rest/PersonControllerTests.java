package com.avanza.tea.profiles.interfaces.rest;

import com.avanza.tea.profiles.application.handlers.commands.RegisterPersonCommandHandler;
import com.avanza.tea.profiles.application.handlers.commands.UpdatePersonCommandHandler;
import com.avanza.tea.profiles.application.handlers.queries.GetAllPersonsQueryHandler;
import com.avanza.tea.profiles.application.handlers.queries.GetPersonByIdQueryHandler;
import com.avanza.tea.profiles.domain.model.aggregates.Person;
import com.avanza.tea.profiles.domain.model.enums.DocumentType;
import com.avanza.tea.profiles.domain.model.valueobjets.Email;
import com.avanza.tea.profiles.domain.model.valueobjets.Identity;
import com.avanza.tea.profiles.domain.model.valueobjets.Phone;
import com.avanza.tea.profiles.domain.repositories.PersonRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class PersonControllerTests {
    private final PersonRepository persons = mock(PersonRepository.class);
    private final Person person = new Person(2L, "Ana", "Pérez", DocumentType.DNI,
            new Identity(DocumentType.DNI, "12345678"), new Email("ana@gmail.com"), new Phone("987654321"));
    private MockMvc mvc;

    @BeforeEach
    void setUp() {
        mvc = MockMvcBuilders.standaloneSetup(new PersonController(
                new RegisterPersonCommandHandler(persons), new GetPersonByIdQueryHandler(persons),
                new GetAllPersonsQueryHandler(persons), new UpdatePersonCommandHandler(persons))).build();
    }

    @Test
    void listsPersons() throws Exception {
        when(persons.findAll()).thenReturn(List.of(person));
        mvc.perform(get("/api/persons"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].name").value("Ana"));
    }

    @Test
    void readsPersonById() throws Exception {
        when(persons.findById(2L)).thenReturn(Optional.of(person));
        mvc.perform(get("/api/persons/2"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Ana"));
    }

    @Test
    void updatesPerson() throws Exception {
        when(persons.findById(2L)).thenReturn(Optional.of(person));
        when(persons.savePerson(person)).thenReturn(person);
        mvc.perform(put("/api/persons/2").contentType(MediaType.APPLICATION_JSON).content("""
                {"name":"María","lastname":"Pérez","documentType":"PASSPORT","identity":"AB123456",
                 "email":"ana@gmail.com","phone":"987654321"}
                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("María"))
                .andExpect(jsonPath("$.identity").value("AB123456"));
        assertEquals(DocumentType.PASSPORT, person.getIdentity().type());
    }
}
