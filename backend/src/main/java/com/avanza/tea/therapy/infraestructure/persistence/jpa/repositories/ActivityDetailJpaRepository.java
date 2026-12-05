package com.avanza.tea.therapy.infraestructure.persistence.jpa.repositories;

import com.avanza.tea.therapy.infraestructure.persistence.jpa.entities.ActivityDetailEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ActivityDetailJpaRepository extends JpaRepository<ActivityDetailEntity, Long> {
    // operaciones que no estan en ActivityDetailRepository de domain
    List<ActivityDetailEntity> findByIdRoutineOrderByActivityOrderAsc(Long idRoutine);
    boolean existsByIdRoutineAndActivityOrderAndStatus(Long idRoutine, Integer activityOrder, String status);
}
