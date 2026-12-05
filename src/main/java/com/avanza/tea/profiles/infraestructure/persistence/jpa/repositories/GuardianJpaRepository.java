package com.avanza.tea.profiles.infraestructure.persistence.jpa.repositories;

import com.avanza.tea.profiles.infraestructure.persistence.jpa.entities.GuardianEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface GuardianJpaRepository extends JpaRepository<GuardianEntity, Long> {
    // se define operacion que no estan en GuardianRepository de domain

    Optional<GuardianEntity> findByDni(String dni);

}
