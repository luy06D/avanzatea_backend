package com.avanza.tea.iam.interfaces.rest;

import com.avanza.tea.iam.application.handlers.commands.InactivateUserCommandHandler;
import com.avanza.tea.iam.application.handlers.commands.RegisterUserCommandHandler;
import com.avanza.tea.iam.application.handlers.commands.UpdateUserCommandHandler;
import com.avanza.tea.iam.application.handlers.queries.GetAllUsersQueryHandler;
import com.avanza.tea.iam.application.handlers.queries.GetUserByIdQueryHandler;
import com.avanza.tea.iam.domain.model.aggregates.User;
import com.avanza.tea.iam.domain.model.enums.RolUser;
import com.avanza.tea.iam.domain.model.enums.StateUser;
import com.avanza.tea.iam.domain.model.valueobjets.Password;
import com.avanza.tea.iam.domain.model.valueobjets.UserName;
import com.avanza.tea.iam.domain.repositories.UserRepository;
import com.avanza.tea.profiles.domain.repositories.PersonRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.util.Optional;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class UserControllerUpdateTests {
    private static final String REQUEST = """
            {"idperson":2,"username":"nazario","role":"admin"}
            """;

    private final UserRepository users = mock(UserRepository.class);
    private final PersonRepository persons = mock(PersonRepository.class);
    private MockMvc mvc;

    @BeforeEach
    void setUp() {
        UserController controller = new UserController(
                new RegisterUserCommandHandler(users), new GetUserByIdQueryHandler(users),
                new GetAllUsersQueryHandler(users), new UpdateUserCommandHandler(users, persons),
                new InactivateUserCommandHandler(users));
        mvc = MockMvcBuilders.standaloneSetup(controller).build();
    }

    @Test
    void registersUserWithHashedPasswordAndKeepsItOutOfTheResponse() throws Exception {
        String password = "prueba123";
        BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();
        when(users.saveUser(any(User.class))).thenAnswer(invocation -> {
            User user = invocation.getArgument(0);
            assertTrue(encoder.matches(password, user.getPassword().password()));
            return user;
        });

        mvc.perform(post("/api/users").contentType(MediaType.APPLICATION_JSON).content("""
                {"idperson":2,"username":"nazario","password":"prueba123","role":"admin"}
                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.username").value("nazario"))
                .andExpect(jsonPath("$.password").doesNotExist());
        verify(users).saveUser(any(User.class));
    }

    @Test
    void updatesUserWithoutLoadingPersonDocument() throws Exception {
        when(users.findById(2L)).thenReturn(Optional.of(existingUser()));
        when(persons.existsById(2L)).thenReturn(true);
        when(users.saveUser(any(User.class))).thenAnswer(invocation -> invocation.getArgument(0));

        mvc.perform(put("/api/users/2").contentType(MediaType.APPLICATION_JSON).content(REQUEST))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.idUser").value(2))
                .andExpect(jsonPath("$.idPerson").value(2))
                .andExpect(jsonPath("$.username").value("nazario"))
                .andExpect(jsonPath("$.role").value("ADMIN"));

        verify(persons, never()).findById(2L);
    }

    @Test
    void rejectsAnUnknownPersonWithoutSaving() throws Exception {
        when(users.findById(2L)).thenReturn(Optional.of(existingUser()));

        mvc.perform(put("/api/users/2").contentType(MediaType.APPLICATION_JSON).content(REQUEST))
                .andExpect(status().isBadRequest());

        verify(users, never()).saveUser(any(User.class));
    }

    @Test
    void returnsNotFoundWhenUserDoesNotExist() throws Exception {
        when(users.findById(2L)).thenReturn(Optional.empty());

        mvc.perform(put("/api/users/2").contentType(MediaType.APPLICATION_JSON).content(REQUEST))
                .andExpect(status().isNotFound());
    }

    private User existingUser() {
        return new User(2L, 2L, new UserName("anterior"), new Password("prueba123"),
                RolUser.TERAPEUTA, StateUser.ACTIVE);
    }

    @Test
    void listsUsers() throws Exception {
        when(users.findAll()).thenReturn(List.of(existingUser()));
        mvc.perform(get("/api/users"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].idUser").value(2));
    }

    @Test
    void readsUserById() throws Exception {
        when(users.findById(2L)).thenReturn(Optional.of(existingUser()));
        mvc.perform(get("/api/users/2"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("ACTIVE"));
    }

    @Test
    void deactivatesUser() throws Exception {
        User user = existingUser();
        when(users.findById(2L)).thenReturn(Optional.of(user));
        mvc.perform(delete("/api/users/2")).andExpect(status().isNoContent());
        org.junit.jupiter.api.Assertions.assertEquals(StateUser.INACTIVE, user.getStatus());
        verify(users).saveUser(user);
    }
}
