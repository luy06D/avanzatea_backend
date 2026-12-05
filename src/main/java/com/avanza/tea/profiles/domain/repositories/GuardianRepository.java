package com.avanza.tea.profiles.domain.repositories;

import com.avanza.tea.profiles.domain.model.aggregates.Guardian;

import java.util.List;
import java.util.Optional;

// Repository : define las operaciones de guardado y busqueda.
public interface GuardianRepository {
    Guardian saveGuardian(Guardian guardian); // saveGuardian & update
    Optional<Guardian> findById(Long id);
    List<Guardian> findAll();
    Optional<Guardian> findByDni(String dni);
}
