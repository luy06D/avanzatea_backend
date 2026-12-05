package com.avanza.tea.iam.application.handlers.commands;

import com.avanza.tea.iam.domain.model.enums.StateUser;
import com.avanza.tea.iam.domain.repositories.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class InactivateUserCommandHandler {
    private final UserRepository userRepository;

    public InactivateUserCommandHandler(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @Transactional
    public boolean handle(Long idUser) {
        return userRepository.findById(idUser).map(user -> {
            if (user.getStatus() != StateUser.INACTIVE) {
                user.inactiveUser();
                userRepository.saveUser(user);
            }
            return true;
        }).orElse(false);
    }
}
