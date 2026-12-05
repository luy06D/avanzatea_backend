package com.avanza.tea.iam.interfaces.rest;

import com.avanza.tea.iam.application.commands.RegisterUserCommand;
import com.avanza.tea.iam.application.dto.UpdateUserCommand;
import com.avanza.tea.iam.application.dto.UserResponseDto;
import com.avanza.tea.iam.application.handlers.commands.InactivateUserCommandHandler;
import com.avanza.tea.iam.application.handlers.commands.RegisterUserCommandHandler;
import com.avanza.tea.iam.application.handlers.commands.UpdateUserCommandHandler;
import com.avanza.tea.iam.application.handlers.queries.GetAllUsersQueryHandler;
import com.avanza.tea.iam.application.handlers.queries.GetUserByIdQueryHandler;
import com.avanza.tea.iam.application.queries.GetUserByIdQuery;
import org.springframework.http.HttpStatus;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/users")
public class UserController {

    private final RegisterUserCommandHandler registerUserCommandHandler;
    private final GetUserByIdQueryHandler getUserByIdQueryHandler;
    private final GetAllUsersQueryHandler getAllUsersQueryHandler;
    private final UpdateUserCommandHandler updateUserCommandHandler;
    private final InactivateUserCommandHandler inactivateUserCommandHandler;

    public UserController(RegisterUserCommandHandler registerUserCommandHandler,
                          GetUserByIdQueryHandler getUserByIdQueryHandler,
                          GetAllUsersQueryHandler getAllUsersQueryHandler,
                          UpdateUserCommandHandler updateUserCommandHandler,
                          InactivateUserCommandHandler inactivateUserCommandHandler) {
        this.registerUserCommandHandler = registerUserCommandHandler;
        this.getUserByIdQueryHandler = getUserByIdQueryHandler;
        this.getAllUsersQueryHandler = getAllUsersQueryHandler;
        this.updateUserCommandHandler = updateUserCommandHandler;
        this.inactivateUserCommandHandler = inactivateUserCommandHandler;
    }

    @PostMapping
    public ResponseEntity<UserResponseDto> createUser(@RequestBody RegisterUserCommand command) {
        UserResponseDto responseDto = registerUserCommandHandler.handle(command);
        return ResponseEntity.status(HttpStatus.CREATED).body(responseDto);
    }

    @GetMapping
    public ResponseEntity<List<UserResponseDto>> getAllUsers() {
        return ResponseEntity.ok(getAllUsersQueryHandler.handle());
    }

    @GetMapping("/{idUser}")
    public ResponseEntity<UserResponseDto> getUserById(@PathVariable Long idUser) {
        return ResponseEntity.of(getUserByIdQueryHandler.handle(new GetUserByIdQuery(idUser)));
    }

    @PutMapping("/{idUser}")
    public ResponseEntity<UserResponseDto> updateUser(@PathVariable Long idUser,
                                                      @RequestBody UpdateUserCommand command) {
        UpdateUserCommand update = new UpdateUserCommand(
                idUser, command.idperson(), command.username(), command.role());
        return ResponseEntity.of(updateUserCommandHandler.handle(update));
    }

    @DeleteMapping("/{idUser}")
    public ResponseEntity<Void> inactivateUser(@PathVariable Long idUser) {
        if (!inactivateUserCommandHandler.handle(idUser)) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.noContent().build();
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<String> invalidInput(IllegalArgumentException exception) {
        return ResponseEntity.badRequest().body(exception.getMessage());
    }

    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<String> conflictingData() {
        return ResponseEntity.status(HttpStatus.CONFLICT).body("El nombre de usuario o la persona ya está asociado a una cuenta");
    }
}
