package com.avanza.tea.therapy.infraestructure.persistence.jpa.entities;

import com.avanza.tea.profiles.infraestructure.persistence.jpa.entities.PatientEntity;
import com.avanza.tea.profiles.infraestructure.persistence.jpa.entities.SpecialistEntity;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Entity
@Table(name = "goals")
public class GoalEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "idgoal")
    private Long idGoal;
    @Column(name = "idpatient", nullable = false)
    private Long idPatient;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "idpatient", insertable = false, updatable = false)
    private PatientEntity patient;
    @Column(name = "idspecialist", nullable = false)
    private Long idSpecialist;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "idspecialist", insertable = false, updatable = false)
    private SpecialistEntity specialist;
    @Column(name = "idroutine", nullable = false)
    private Long idRoutine;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "idroutine", insertable = false, updatable = false)
    private RoutineEntity routine;
    @Column(name = "development_area", nullable = false, length = 30)
    private String developmentArea;
    @Column(name = "title", nullable = false, length = 100)
    private String title;
    @Column(name = "description", length = 500)
    private String description;
    @Column(name = "success_criterion", length = 500)
    private String successCriterion;
    @Column(name = "start_date", nullable = false)
    private LocalDate startDate;
    @Column(name = "due_date", nullable = false)
    private LocalDate dueDate;
    @Column(name = "status", nullable = false, length = 20)
    private String status;
}
