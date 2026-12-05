package com.avanza.tea.therapy.domain.repositories;

import com.avanza.tea.therapy.domain.model.aggregates.Routine;

import java.util.List;
import java.util.Optional;

// Repository : define las operaciones de guardado y busqueda.
public interface RoutineRepository {
    Routine saveRoutine(Routine routine); // saveRoutine & update
    Optional<Routine> findById(Long id);
    Optional<Routine> lockById(Long id);
    List<Routine> findAll();
    List<Routine> findByIdPatient(Long idPatient);
}
