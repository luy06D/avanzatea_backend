package com.avanza.tea.profiles.infraestructure.persistence.jpa.adapters;

import com.avanza.tea.profiles.domain.model.aggregates.Patients;
import com.avanza.tea.profiles.domain.repositories.PatientRepository;
import com.avanza.tea.profiles.infraestructure.persistence.jpa.entities.PatientEntity;
import com.avanza.tea.profiles.infraestructure.persistence.jpa.mapper.PatientMapper;
import com.avanza.tea.profiles.infraestructure.persistence.jpa.repositories.PatientJpaRepository;

import jakarta.persistence.EntityManager;
import com.avanza.tea.profiles.infraestructure.persistence.jpa.entities.PersonEntity;
import com.avanza.tea.profiles.infraestructure.persistence.jpa.entities.GuardianEntity;
import com.avanza.tea.profiles.infraestructure.persistence.jpa.entities.SpecialistEntity;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public class PatientRepositoryAdapter implements PatientRepository {

    private final PatientJpaRepository jpaRepository;
    private final PatientMapper patientMapper;

    private final EntityManager entityManager;

    public PatientRepositoryAdapter(PatientJpaRepository jpaRepository, PatientMapper patientMapper, EntityManager entityManager) {
        this.entityManager = entityManager;
        this.jpaRepository = jpaRepository;
        this.patientMapper = patientMapper;
    }


    @Override
    public Patients savePatien(Patients patients) {
        PatientEntity patientEntity = patientMapper.toEntity(patients);
        patientEntity.setPerson(entityManager.getReference(PersonEntity.class, patients.getIdPerson()));
        if (patients.getIdGuardian() != null) {
            patientEntity.setGuardian(entityManager.getReference(GuardianEntity.class, patients.getIdGuardian()));
        }
        if (patients.getIdSpecialist() != null) {
            patientEntity.setSpecialist(entityManager.getReference(SpecialistEntity.class, patients.getIdSpecialist()));
        }
        PatientEntity saved = jpaRepository.save(patientEntity);
        return patientMapper.toDomain(saved);
    }

    @Override
    public Optional<Patients> findById(Long id) {
            return jpaRepository.findById(id).map(patientMapper::toDomain);
    }

    @Override
    public List<Patients> findAll() {
        return jpaRepository.findAll().stream().map(patientMapper::toDomain).toList();
    }


    @Override
    public List<Patients> findByPersonName(String name) {
        return jpaRepository.findByPersonName(name).stream().map(patientMapper::toDomain).toList();
    }
}
