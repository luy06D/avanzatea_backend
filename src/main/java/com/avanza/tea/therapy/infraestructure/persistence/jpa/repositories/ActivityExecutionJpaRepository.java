package com.avanza.tea.therapy.infraestructure.persistence.jpa.repositories;

import com.avanza.tea.therapy.infraestructure.persistence.jpa.entities.ActivityExecutionEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface ActivityExecutionJpaRepository extends JpaRepository<ActivityExecutionEntity, Long> {
    boolean existsByIdActivityDetail(Long detail);
    Optional<ActivityExecutionEntity> findByIdActivityDetailAndExecutionDate(Long detail, LocalDate date);
    List<ActivityExecutionEntity> findByDetail_Routine_IdpatientAndExecutionDateBetweenOrderByExecutionDateDesc(
            Long patient, LocalDate from, LocalDate to);
}
