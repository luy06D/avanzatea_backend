package com.avanza.tea.iam.application.handlers.commands;

import com.avanza.tea.iam.application.dto.UpdateUserCommand;
import com.avanza.tea.iam.application.dto.UserResponseDto;
import com.avanza.tea.iam.domain.model.enums.RolUser;
import com.avanza.tea.iam.domain.model.valueobjets.UserName;
import com.avanza.tea.iam.domain.repositories.UserRepository;
import com.avanza.tea.profiles.domain.repositories.PersonRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Locale;
import java.util.Optional;

@Service
public class UpdateUserCommandHandler {
    private final UserRepository userRepository;
    private final PersonRepository personRepository;

    public UpdateUserCommandHandler(UserRepository userRepository, PersonRepository personRepository) {
        this.userRepository = userRepository;
        this.personRepository = personRepository;
    }

    @Transactional
    public Optional<UserResponseDto> handle(UpdateUserCommand command) {
        return userRepository.findById(command.iduser()).map(user -> {
            if (command.idperson() == null || !personRepository.existsById(command.idperson())) {
                throw new IllegalArgumentException("La persona indicada no existe");
            }
            if (command.role() == null) {
                throw new IllegalArgumentException("El rol es obligatorio");
            }
            RolUser role = RolUser.valueOf(command.role().toUpperCase(Locale.ROOT));
            user.updateInfo(command.idperson(), new UserName(command.username()), role);
            return UserResponseDto.fromDomain(userRepository.saveUser(user));
        });
    }
}
