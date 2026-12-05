package com.avanza.tea.iam.application.handlers.commands;

import com.avanza.tea.iam.application.commands.RegisterUserCommand;
import com.avanza.tea.iam.application.dto.UserResponseDto;
import com.avanza.tea.iam.domain.model.aggregates.User;
import com.avanza.tea.iam.domain.model.enums.RolUser;
import com.avanza.tea.iam.domain.model.valueobjets.Password;
import com.avanza.tea.iam.domain.model.valueobjets.UserName;
import com.avanza.tea.iam.domain.repositories.UserRepository;
import com.avanza.tea.iam.application.UserPasswords;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class RegisterUserCommandHandler {
    private final UserRepository userRepository;

    public RegisterUserCommandHandler(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @Transactional
    public UserResponseDto handle(RegisterUserCommand command) {

        // Envolvemos los datos primitivos en sus respectivos Value Objects y enums
        UserName userNameObj = new UserName(command.getUsername());
        if (command.getIdPerson() == null || command.getRole() == null) {
            throw new IllegalArgumentException("La persona y el rol son obligatorios");
        }
        RolUser roleEnum = RolUser.valueOf(command.getRole().toUpperCase(java.util.Locale.ROOT));
        Password hashedPassword = UserPasswords.encode(command.getPassword());

        User user = User.createNew(
                command.getIdPerson(),
                userNameObj,
                hashedPassword,
                roleEnum
        );

        // Guardamos mediante el puerto
        User savedUser = userRepository.saveUser(user);

        // Retornamos el DTO completo usando el mapeador o construyéndolo directamente
        return UserResponseDto.fromDomain(savedUser);
    }

}
