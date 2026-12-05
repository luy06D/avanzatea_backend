package com.avanza.tea.iam.application.handlers.queries;

import com.avanza.tea.iam.application.dto.UserResponseDto;
import com.avanza.tea.iam.application.queries.GetUserByIdQuery;
import com.avanza.tea.iam.domain.repositories.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Service
public class GetUserByIdQueryHandler {
    private final UserRepository userRepository;

    public GetUserByIdQueryHandler(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @Transactional(readOnly = true)
    public Optional<UserResponseDto> handle(GetUserByIdQuery query) {
        return userRepository.findById(query.getIdUser()).map(UserResponseDto::fromDomain);
    }
}
