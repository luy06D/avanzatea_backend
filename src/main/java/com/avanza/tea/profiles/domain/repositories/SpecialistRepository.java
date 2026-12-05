package com.avanza.tea.profiles.domain.repositories;

import com.avanza.tea.profiles.domain.model.aggregates.Specialist;
import com.avanza.tea.profiles.domain.model.enums.SpecialistStatus;
import com.avanza.tea.profiles.domain.model.enums.SpecialistType;

import java.util.List;
import java.util.Optional;

public interface SpecialistRepository {
    Specialist saveSpecialist(Specialist specialist);
    Optional<Specialist> findById(Long id);
    List<Specialist> findAll();
    List<Specialist> findBySpecialty(SpecialistType specialty);
    List<Specialist> findBySpecialtyAndStatus(SpecialistType specialty, SpecialistStatus status);
}
