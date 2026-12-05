package com.avanza.tea.iam.application.handlers.commands;

import com.avanza.tea.iam.application.commands.LoginUserCommand;
import com.avanza.tea.iam.application.dto.UserResponseDto;
import com.avanza.tea.iam.domain.model.aggregates.User;
import com.avanza.tea.iam.domain.model.enums.StateUser;
import com.avanza.tea.iam.domain.repositories.UserRepository;
import com.avanza.tea.iam.application.UserPasswords;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Service
public class LoginUserCommandHandler {

    private final UserRepository userRepository;
    private final String fallbackHash = UserPasswords.encode("invalid-login-placeholder").password();


    public LoginUserCommandHandler(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @Transactional(readOnly = true)
    public Optional<UserResponseDto> handle(LoginUserCommand command) {
        if (!UserPasswords.canVerify(command.getPassword())) {
            return Optional.empty();
        }

        Optional<User> user = userRepository.findByEmail(command.getEmail());
        String hash = user.map(account -> account.getPassword().password()).orElse(fallbackHash);
        if (!UserPasswords.matches(command.getPassword(), hash)) {
            return Optional.empty();
        }
        return user.filter(account -> account.getStatus() == StateUser.ACTIVE)
                .map(UserResponseDto::fromDomain);
    }
}
