package com.avanza.tea.therapy.infraestructure.persistence.jpa.repositories;

import com.avanza.tea.therapy.infraestructure.persistence.jpa.entities.RoutineEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface RoutineJpaRepository extends JpaRepository<RoutineEntity, Long> {
    // se define operacion que no estan en RoutineRepository de domain

    List<RoutineEntity> findByIdpatient(Long idpatient);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select routine from RoutineEntity routine where routine.idroutine = :id")
    Optional<RoutineEntity> lockById(@Param("id") Long id);

}
