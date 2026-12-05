package com.avanza.tea.iam.interfaces.rest;

import com.avanza.tea.iam.application.commands.LoginUserCommand;
import com.avanza.tea.iam.application.dto.UserResponseDto;
import com.avanza.tea.iam.application.handlers.commands.LoginUserCommandHandler;
import com.avanza.tea.iam.application.handlers.queries.GetUserByIdQueryHandler;
import com.avanza.tea.iam.application.queries.GetUserByIdQuery;
import com.avanza.tea.iam.domain.model.enums.StateUser;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import org.springframework.http.CacheControl;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Optional;

@RestController
@RequestMapping("/api/auth")
public class AuthController {
    static final String USER_ID = "authenticatedUserId";

    private final LoginUserCommandHandler loginUser;
    private final GetUserByIdQueryHandler getUserById;

    public AuthController(LoginUserCommandHandler loginUser, GetUserByIdQueryHandler getUserById) {
        this.loginUser = loginUser;
        this.getUserById = getUserById;
    }

    @PostMapping(value = "/login", consumes = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<UserResponseDto> login(@RequestBody LoginRequest request, HttpServletRequest httpRequest) {
        Optional<UserResponseDto> user = loginUser.handle(new LoginUserCommand(request.email(), request.password()));
        if (user.isEmpty()) {
            return unauthorized();
        }

        HttpSession session = httpRequest.getSession();
        httpRequest.changeSessionId();
        session.setAttribute(USER_ID, user.get().idUser());
        return ResponseEntity.ok().cacheControl(CacheControl.noStore()).body(user.get());
    }

    @GetMapping("/session")
    public ResponseEntity<UserResponseDto> session(HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        if (session == null || !(session.getAttribute(USER_ID) instanceof Long id)) {
            return unauthorized();
        }

        Optional<UserResponseDto> user = getUserById.handle(new GetUserByIdQuery(id))
                .filter(account -> StateUser.ACTIVE.name().equals(account.status()));
        if (user.isEmpty()) {
            session.invalidate();
            return unauthorized();
        }
        return ResponseEntity.ok().cacheControl(CacheControl.noStore()).body(user.get());
    }

    @DeleteMapping("/session")
    public ResponseEntity<Void> logout(HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        if (session != null) {
            session.invalidate();
        }
        return ResponseEntity.noContent().cacheControl(CacheControl.noStore()).build();
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<String> invalidInput(IllegalArgumentException exception) {
        return ResponseEntity.badRequest().cacheControl(CacheControl.noStore()).body(exception.getMessage());
    }

    private ResponseEntity<UserResponseDto> unauthorized() {
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED).cacheControl(CacheControl.noStore()).build();
    }

    public record LoginRequest(String email, String password) {}
}
