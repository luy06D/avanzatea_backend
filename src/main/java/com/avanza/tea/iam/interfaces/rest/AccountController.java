package com.avanza.tea.iam.interfaces.rest;

import com.avanza.tea.iam.application.AccountService;
import com.avanza.tea.iam.application.AccountService.DirectoryEntry;
import com.avanza.tea.iam.application.AccountService.PasswordRequest;
import com.avanza.tea.iam.application.AccountService.ProfileRequest;
import com.avanza.tea.iam.application.AccountService.SignupRequest;
import com.avanza.tea.iam.application.dto.UserResponseDto;
import com.avanza.tea.iam.domain.model.enums.RolUser;
import com.avanza.tea.iam.domain.model.enums.StateUser;
import com.avanza.tea.profiles.application.dto.PersonResponseDto;
import jakarta.servlet.http.HttpSession;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api")
public class AccountController {
    private final AccountService accounts;

    public AccountController(AccountService accounts) {
        this.accounts = accounts;
    }

    @PostMapping(value = "/auth/register", consumes = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<UserResponseDto> register(@RequestBody SignupRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(accounts.register(request));
    }

    @GetMapping("/auth/profile")
    public ResponseEntity<PersonResponseDto> profile(HttpSession session) {
        Long userId = (Long) session.getAttribute(AuthController.USER_ID);
        return ResponseEntity.of(accounts.activeAccount(userId).flatMap(user -> accounts.profile(user.idPerson())));
    }

    @PutMapping(value = "/auth/profile", consumes = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<PersonResponseDto> updateProfile(HttpSession session, @RequestBody ProfileRequest request) {
        Long userId = (Long) session.getAttribute(AuthController.USER_ID);
        return ResponseEntity.of(accounts.activeAccount(userId)
                .flatMap(user -> accounts.updateProfile(user.idPerson(), request)));
    }

    @PutMapping(value = "/auth/password", consumes = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<String> changePassword(HttpSession session, @RequestBody PasswordRequest request) {
        Long userId = (Long) session.getAttribute(AuthController.USER_ID);
        if (!accounts.changePassword(userId, request)) {
            return ResponseEntity.badRequest().body("La contraseña actual es incorrecta");
        }
        session.invalidate();
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/users/directory")
    public List<DirectoryEntry> directory(@RequestParam(required = false) String search,
                                          @RequestParam(required = false) RolUser role,
                                          @RequestParam(required = false) StateUser status) {
        return accounts.directory(search, role, status);
    }

    @PatchMapping("/users/{id}/status")
    public ResponseEntity<UserResponseDto> changeStatus(@PathVariable Long id, @RequestBody StatusRequest request) {
        return ResponseEntity.of(accounts.changeStatus(id, request.status()));
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<String> invalidInput(IllegalArgumentException exception) {
        return ResponseEntity.badRequest().body(exception.getMessage());
    }

    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<String> conflictingData() {
        return ResponseEntity.status(HttpStatus.CONFLICT).body("El documento, correo, teléfono o usuario ya está en uso");
    }

    public record StatusRequest(StateUser status) {}
}
