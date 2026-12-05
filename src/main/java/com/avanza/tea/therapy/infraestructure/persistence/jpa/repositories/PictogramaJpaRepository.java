package com.avanza.tea.therapy.infraestructure.persistence.jpa.repositories;

import com.avanza.tea.therapy.infraestructure.persistence.jpa.entities.PictogramaEntity;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PictogramaJpaRepository extends JpaRepository<PictogramaEntity, Long> {
}