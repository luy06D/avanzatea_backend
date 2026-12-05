package com.avanza.tea.profiles.infraestructure.persistence.jpa.repositories;

import com.avanza.tea.profiles.infraestructure.persistence.jpa.entities.SpecialistEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface SpecialistJpaRepository extends JpaRepository<SpecialistEntity, Long> {

    List<SpecialistEntity> findBySpecialty(String specialty);
    List<SpecialistEntity> findBySpecialtyAndStatus(String specialty, String status);
}
