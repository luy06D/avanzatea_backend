package com.avanza.tea.profiles.infraestructure.persistence.jpa.adapters;

import com.avanza.tea.profiles.domain.model.aggregates.Guardian;
import com.avanza.tea.profiles.domain.repositories.GuardianRepository;
import com.avanza.tea.profiles.infraestructure.persistence.jpa.entities.GuardianEntity;
import com.avanza.tea.profiles.infraestructure.persistence.jpa.entities.PersonEntity;
import com.avanza.tea.profiles.infraestructure.persistence.jpa.mapper.GuardianMapper;
import com.avanza.tea.profiles.infraestructure.persistence.jpa.repositories.GuardianJpaRepository;
import jakarta.persistence.EntityManager;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public class GuardianRepositoryAdapter implements GuardianRepository {

    private final GuardianJpaRepository jpaRepository;
    private final GuardianMapper guardianMapper;
    private final EntityManager entityManager;

    public GuardianRepositoryAdapter(GuardianJpaRepository jpaRepository, GuardianMapper guardianMapper, EntityManager entityManager) {
        this.jpaRepository = jpaRepository;
        this.guardianMapper = guardianMapper;
        this.entityManager = entityManager;
    }

    // Save maneja creación y actualización
    @Override
    public Guardian saveGuardian(Guardian guardian) {
        GuardianEntity guardianEntity = guardianMapper.toEntity(guardian);
        guardianEntity.setPerson(entityManager.getReference(PersonEntity.class, guardian.getIdPerson()));
        GuardianEntity saved = jpaRepository.save(guardianEntity);
        return guardianMapper.toDomain(saved);
    }

    @Override
    public Optional<Guardian> findById(Long id) {
        return jpaRepository.findById(id).map(guardianMapper::toDomain);
    }

    @Override
    public List<Guardian> findAll() {
        return jpaRepository.findAll().stream()
                .map(guardianMapper::toDomain).toList();
    }

    @Override
    public Optional<Guardian> findByDni(String dni) {
        return jpaRepository.findByDni(dni)
                .map(guardianMapper::toDomain);
    }

}
