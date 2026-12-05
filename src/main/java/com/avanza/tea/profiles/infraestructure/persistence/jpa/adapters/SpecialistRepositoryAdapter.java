package com.avanza.tea.profiles.infraestructure.persistence.jpa.adapters;

import com.avanza.tea.profiles.domain.model.aggregates.Specialist;
import com.avanza.tea.profiles.domain.model.enums.SpecialistStatus;
import com.avanza.tea.profiles.domain.model.enums.SpecialistType;
import com.avanza.tea.profiles.domain.repositories.SpecialistRepository;
import com.avanza.tea.profiles.infraestructure.persistence.jpa.entities.SpecialistEntity;
import com.avanza.tea.profiles.infraestructure.persistence.jpa.mapper.SpecialistMapper;
import com.avanza.tea.profiles.infraestructure.persistence.jpa.repositories.SpecialistJpaRepository;

import jakarta.persistence.EntityManager;
import com.avanza.tea.profiles.infraestructure.persistence.jpa.entities.PersonEntity;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public class SpecialistRepositoryAdapter implements SpecialistRepository {

    private final SpecialistJpaRepository specialistJpaRepository;
    private final SpecialistMapper specialistMapper;

    private final EntityManager entityManager;

    public SpecialistRepositoryAdapter(SpecialistJpaRepository specialistJpaRepository, SpecialistMapper specialistMapper, EntityManager entityManager) {
        this.entityManager = entityManager;
        this.specialistJpaRepository = specialistJpaRepository;
        this.specialistMapper = specialistMapper;
    }


    @Override
    public Specialist saveSpecialist(Specialist specialist) {
        SpecialistEntity specialistEntity = specialistMapper.toEntity(specialist);
        specialistEntity.setPerson(entityManager.getReference(PersonEntity.class, specialist.getIdPerson()));
        SpecialistEntity saved = specialistJpaRepository.save(specialistEntity);

        return specialistMapper.toDomain(saved);
    }

    @Override
    public Optional<Specialist> findById(Long id) {
        return specialistJpaRepository.findById(id).map(specialistMapper::toDomain);
    }

    @Override
    public List<Specialist> findAll() {
        return specialistJpaRepository.findAll().stream().map(specialistMapper::toDomain).toList();
    }

    @Override
    public List<Specialist> findBySpecialty(SpecialistType specialty) {
        return specialistJpaRepository.findBySpecialty(specialty.name()).stream().map(specialistMapper::toDomain).toList();
    }

    @Override
    public List<Specialist> findBySpecialtyAndStatus(SpecialistType specialty, SpecialistStatus status) {
        return specialistJpaRepository.findBySpecialtyAndStatus(specialty.name(), status.name()).stream().map(specialistMapper::toDomain).toList();
    }
}
