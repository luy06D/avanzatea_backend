package com.avanza.tea.therapy.domain.repositories;

import com.avanza.tea.therapy.domain.model.aggregates.Goal;

import java.util.List;
import java.util.Optional;

// Repository : define las operaciones de guardado y busqueda.
public interface GoalRepository {
    Goal saveGoal(Goal goal); // save & update
    Optional<Goal> findById(Long id);
    Optional<Goal> lockById(Long id);
    List<Goal> findAll();
    List<Goal> findByPatientId(Long idPatient);
    List<Goal> findByRoutineId(Long idRoutine);
}
