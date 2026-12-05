package com.avanza.tea.profiles.domain.repositories;

import com.avanza.tea.profiles.domain.model.aggregates.Patients;

import java.util.List;
import java.util.Optional;

public interface PatientRepository {
    Patients savePatien(Patients patients);
    Optional<Patients> findById(Long id);
    List<Patients> findAll();
    List<Patients> findByPersonName(String name);
}
