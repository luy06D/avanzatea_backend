package com.avanza.tea.therapy.infraestructure.persistence.jpa.adapters;

import com.avanza.tea.therapy.domain.model.aggregates.ActivityExecution;
import com.avanza.tea.therapy.domain.repositories.ActivityExecutionRepository;
import com.avanza.tea.therapy.infraestructure.persistence.jpa.mapper.ActivityExecutionMapper;
import com.avanza.tea.therapy.infraestructure.persistence.jpa.repositories.ActivityExecutionJpaRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
@RequiredArgsConstructor
public class ActivityExecutionRepositoryAdapter implements ActivityExecutionRepository {
    private final ActivityExecutionJpaRepository jpa;
    private final ActivityExecutionMapper mapper;

    @Override
    public Optional<ActivityExecution> find(Long detail, LocalDate date) {
        return jpa.findByIdActivityDetailAndExecutionDate(detail, date).map(mapper::toDomain);
    }

    @Override
    public List<ActivityExecution> list(Long patient, LocalDate from, LocalDate to) {
        return jpa.findByDetail_Routine_IdpatientAndExecutionDateBetweenOrderByExecutionDateDesc(patient, from, to)
                .stream().map(mapper::toDomain).toList();
    }

    @Override
    public boolean existsForDetail(Long detail) {
        return jpa.existsByIdActivityDetail(detail);
    }

    @Override
    public ActivityExecution save(ActivityExecution execution) {
        return mapper.toDomain(jpa.save(mapper.toEntity(execution)));
    }
}
