package com.avanza.tea.therapy.infraestructure.persistence.jpa.adapters;

import com.avanza.tea.therapy.domain.model.aggregates.Routine;
import com.avanza.tea.therapy.domain.repositories.RoutineRepository;
import com.avanza.tea.therapy.infraestructure.persistence.jpa.entities.RoutineEntity;
import com.avanza.tea.therapy.infraestructure.persistence.jpa.mapper.RoutineMapper;
import com.avanza.tea.therapy.infraestructure.persistence.jpa.repositories.RoutineJpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public class RoutineRepositoryAdapter implements RoutineRepository {

    private final RoutineJpaRepository jpaRepository;
    private final RoutineMapper routineMapper;

    public RoutineRepositoryAdapter(RoutineJpaRepository jpaRepository, RoutineMapper routineMapper) {
        this.jpaRepository = jpaRepository;
        this.routineMapper = routineMapper;
    }

    // Save maneja creación y actualización
    @Override
    public Routine saveRoutine(Routine routine) {
        RoutineEntity routineEntity = routineMapper.toEntity(routine);
        RoutineEntity saved = jpaRepository.save(routineEntity);
        return routineMapper.toDomain(saved);
    }

    @Override
    public Optional<Routine> findById(Long id) {
        return jpaRepository.findById(id).map(routineMapper::toDomain);
    }

    @Override
    public Optional<Routine> lockById(Long id) {
        return jpaRepository.lockById(id).map(routineMapper::toDomain);
    }

    @Override
    public List<Routine> findAll() {
        return jpaRepository.findAll().stream()
                .map(routineMapper::toDomain).toList();
    }

    @Override
    public List<Routine> findByIdPatient(Long idPatient) {
        return jpaRepository.findByIdpatient(idPatient).stream()
                .map(routineMapper::toDomain).toList();
    }

}
