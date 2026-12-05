package com.avanza.tea.iam.application.handlers.queries;

import com.avanza.tea.iam.application.dto.UserResponseDto;
import com.avanza.tea.iam.domain.repositories.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class GetAllUsersQueryHandler {
    private final UserRepository userRepository;

    public GetAllUsersQueryHandler(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @Transactional(readOnly = true)
    public List<UserResponseDto> handle() {
        return userRepository.findAll().stream()
                .map(UserResponseDto::fromDomain)
                .toList();
    }
}
