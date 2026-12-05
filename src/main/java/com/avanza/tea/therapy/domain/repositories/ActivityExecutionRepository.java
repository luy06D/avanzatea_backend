package com.avanza.tea.therapy.domain.repositories;

import com.avanza.tea.therapy.domain.model.aggregates.ActivityExecution;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface ActivityExecutionRepository {
    Optional<ActivityExecution> find(Long detail, LocalDate date);
    List<ActivityExecution> list(Long patient, LocalDate from, LocalDate to);
    boolean existsForDetail(Long detail);
    ActivityExecution save(ActivityExecution execution);
}
