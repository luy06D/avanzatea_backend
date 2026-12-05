package com.avanza.tea.iam.interfaces.rest;

import com.avanza.tea.iam.application.handlers.commands.LoginUserCommandHandler;
import com.avanza.tea.iam.application.handlers.queries.GetUserByIdQueryHandler;
import com.avanza.tea.iam.domain.model.aggregates.User;
import com.avanza.tea.iam.domain.model.enums.RolUser;
import com.avanza.tea.iam.domain.model.enums.StateUser;
import com.avanza.tea.iam.domain.model.valueobjets.Password;
import com.avanza.tea.iam.domain.model.valueobjets.UserName;
import com.avanza.tea.iam.domain.repositories.UserRepository;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class AuthControllerTests {
    @Test
    void authenticatesByEmailAndManagesTheSession() throws Exception {
        UserRepository users = mock(UserRepository.class);
        var mvc = MockMvcBuilders.standaloneSetup(new AuthController(
                new LoginUserCommandHandler(users), new GetUserByIdQueryHandler(users))).build();
        String hash = new BCryptPasswordEncoder(4).encode("prueba123");
        User user = new User(1L, 2L, new UserName("nazario"), new Password(hash), RolUser.ADMIN, StateUser.ACTIVE);
        when(users.findByEmail("prueba@example.com")).thenReturn(Optional.of(user));
        when(users.findById(1L)).thenReturn(Optional.of(user));

        mvc.perform(get("/api/auth/session")).andExpect(status().isUnauthorized());
        mvc.perform(post("/api/auth/login").contentType(MediaType.APPLICATION_JSON).content("""
                {"email":"prueba@example.com","password":"incorrecta"}
                """)).andExpect(status().isUnauthorized());

        String credentials = """
                {"email":"PRUEBA@example.com","password":"prueba123"}
                """;
        var result = mvc.perform(post("/api/auth/login").contentType(MediaType.APPLICATION_JSON).content(credentials))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.username").value("nazario"))
                .andExpect(jsonPath("$.password").doesNotExist())
                .andReturn();
        var session = (MockHttpSession) result.getRequest().getSession(false);
        mvc.perform(get("/api/auth/session").session(session)).andExpect(status().isOk());
        mvc.perform(delete("/api/auth/session").session(session)).andExpect(status().isNoContent());
        assertTrue(session.isInvalid());

        user.inactiveUser();
        mvc.perform(post("/api/auth/login").contentType(MediaType.APPLICATION_JSON).content(credentials))
                .andExpect(status().isUnauthorized());
    }
}
