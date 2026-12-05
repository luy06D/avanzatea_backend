package com.avanza.tea.therapy.infraestructure.persistence.jpa.adapters;

import com.avanza.tea.therapy.domain.model.aggregates.Goal;
import com.avanza.tea.therapy.domain.repositories.GoalRepository;
import com.avanza.tea.therapy.infraestructure.persistence.jpa.entities.GoalEntity;
import com.avanza.tea.therapy.infraestructure.persistence.jpa.mapper.GoalMapper;
import com.avanza.tea.therapy.infraestructure.persistence.jpa.repositories.GoalJpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public class GoalRepositoryAdapter implements GoalRepository {

    private final GoalJpaRepository jpaRepository;
    private final GoalMapper mapper;

    public GoalRepositoryAdapter(GoalJpaRepository jpaRepository, GoalMapper mapper) {
        this.jpaRepository = jpaRepository;
        this.mapper = mapper;
    }

    // Save maneja creación y actualización
    @Override
    public Goal saveGoal(Goal goal) {
        GoalEntity saved = jpaRepository.save(mapper.toEntity(goal));
        return mapper.toDomain(saved);
    }

    @Override
    public Optional<Goal> findById(Long id) {
        return jpaRepository.findById(id).map(mapper::toDomain);
    }

    @Override
    public Optional<Goal> lockById(Long id) {
        return jpaRepository.lockById(id).map(mapper::toDomain);
    }

    @Override
    public List<Goal> findAll() {
        return jpaRepository.findAll().stream().map(mapper::toDomain).toList();
    }

    @Override
    public List<Goal> findByPatientId(Long idPatient) {
        return jpaRepository.findByIdPatient(idPatient).stream().map(mapper::toDomain).toList();
    }

    @Override
    public List<Goal> findByRoutineId(Long idRoutine) {
        return jpaRepository.findByIdRoutine(idRoutine).stream().map(mapper::toDomain).toList();
    }
}
