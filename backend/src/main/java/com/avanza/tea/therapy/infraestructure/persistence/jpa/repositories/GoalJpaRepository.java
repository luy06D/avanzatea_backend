package com.avanza.tea.therapy.infraestructure.persistence.jpa.repositories;

import com.avanza.tea.therapy.infraestructure.persistence.jpa.entities.GoalEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface GoalJpaRepository extends JpaRepository<GoalEntity, Long> {
    List<GoalEntity> findByIdPatient(Long idPatient);
    List<GoalEntity> findByIdRoutine(Long idRoutine);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select goal from GoalEntity goal where goal.idGoal = :id")
    Optional<GoalEntity> lockById(@Param("id") Long id);
}
