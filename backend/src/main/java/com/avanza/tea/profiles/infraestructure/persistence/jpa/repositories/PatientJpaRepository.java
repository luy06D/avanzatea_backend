package com.avanza.tea.profiles.infraestructure.persistence.jpa.repositories;

import com.avanza.tea.profiles.domain.model.aggregates.Patients;
import com.avanza.tea.profiles.infraestructure.persistence.jpa.entities.PatientEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface PatientJpaRepository extends JpaRepository<PatientEntity, Long> {

    @Query("""
        SELECT pt FROM PatientEntity pt 
        JOIN pt.person pe 
        WHERE LOWER(pe.name) LIKE LOWER(CONCAT('%', :name, '%')) 
           OR LOWER(pe.lastname) LIKE LOWER(CONCAT('%', :name, '%'))
    """)
    List<PatientEntity> findByPersonName(@Param("name") String name);
}
