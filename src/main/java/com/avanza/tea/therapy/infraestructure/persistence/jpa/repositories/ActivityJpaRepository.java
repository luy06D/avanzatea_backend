package com.avanza.tea.therapy.infraestructure.persistence.jpa.repositories;

import com.avanza.tea.therapy.infraestructure.persistence.jpa.entities.ActivityEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ActivityJpaRepository extends JpaRepository<ActivityEntity, Long> {

    // Buscar actividades por su categoría (en base de datos se guarda como String)
    List<ActivityEntity> findByCategoria(String categoria);

    // Buscar actividades asociadas a un idpictograma específico
    List<ActivityEntity> findByPictograma_IdPictograma(Long idPictograma);
}