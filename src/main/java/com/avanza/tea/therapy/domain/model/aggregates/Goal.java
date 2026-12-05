package com.avanza.tea.therapy.domain.model.aggregates;

import com.avanza.tea.therapy.domain.model.enums.DevelopmentArea;
import com.avanza.tea.therapy.domain.model.enums.StateGoal;
import com.avanza.tea.therapy.domain.model.valueobjects.GoalTitle;

import java.time.LocalDate;

// Meta terapeutica (tabla METAS).
// Paciente, Especialista y Rutina son de otros agregados: solo se guarda su ID.
public class Goal {
    private Long idGoal;
    private Long idPatient;
    private Long idSpecialist;
    private Long idRoutine;
    private DevelopmentArea developmentArea;
    private GoalTitle title;
    private String description;
    private String successCriterion;
    private LocalDate startDate;
    private LocalDate dueDate;
    private StateGoal status;

    public Goal(Long idGoal, Long idPatient, Long idSpecialist, Long idRoutine, DevelopmentArea developmentArea,
                GoalTitle title, String description, LocalDate startDate, LocalDate dueDate, StateGoal status) {
        this.idGoal = idGoal;
        this.idPatient = idPatient;
        this.idSpecialist = idSpecialist;
        this.idRoutine = idRoutine;
        this.developmentArea = developmentArea;
        this.title = title;
        this.description = description;
        this.startDate = startDate;
        this.dueDate = dueDate;
        this.status = status;
    }

    // Crear meta sin ID
    public static Goal createNew(Long idPatient, Long idSpecialist, Long idRoutine, DevelopmentArea developmentArea,
                                 GoalTitle title, String description, LocalDate startDate, LocalDate dueDate) {
        validate(idPatient, idSpecialist, idRoutine, developmentArea, title, startDate, dueDate);
        return new Goal(null, idPatient, idSpecialist, idRoutine, developmentArea, title, description,
                startDate, dueDate, StateGoal.PENDING);
    }

    // Actualizar meta (no cambia el estado)
    public void updateInfo(Long idPatient, Long idSpecialist, Long idRoutine, DevelopmentArea developmentArea,
                           GoalTitle title, String description, LocalDate startDate, LocalDate dueDate) {
        validate(idPatient, idSpecialist, idRoutine, developmentArea, title, startDate, dueDate);
        this.idPatient = idPatient;
        this.idSpecialist = idSpecialist;
        this.idRoutine = idRoutine;
        this.developmentArea = developmentArea;
        this.title = title;
        this.description = description;
        this.startDate = startDate;
        this.dueDate = dueDate;
    }

    // PENDING -> IN_PROGRESS
    public void start() {
        if (this.status != StateGoal.PENDING) {
            throw new IllegalStateException("Only a pending goal can be started.");
        }
        this.status = StateGoal.IN_PROGRESS;
    }

    // IN_PROGRESS -> ACHIEVED
    public void achieve() {
        if (this.status != StateGoal.IN_PROGRESS) {
            throw new IllegalStateException("Only a goal in progress can be achieved.");
        }
        this.status = StateGoal.ACHIEVED;
    }

    // Baja logica
    public void inactive() {
        if (this.status == StateGoal.INACTIVE) {
            throw new IllegalStateException("The goal is already inactive.");
        }
        this.status = StateGoal.INACTIVE;
    }

    // Reactivar: vuelve a PENDING
    public void active() {
        if (this.status != StateGoal.INACTIVE) {
            throw new IllegalStateException("Only an inactive goal can be reactivated.");
        }
        this.status = StateGoal.PENDING;
    }

    private static void validate(Long idPatient, Long idSpecialist, Long idRoutine, DevelopmentArea developmentArea,
                                 GoalTitle title, LocalDate startDate, LocalDate dueDate) {
        if (idPatient == null) {
            throw new IllegalArgumentException("The idPatient cannot be empty.");
        }
        if (idSpecialist == null) {
            throw new IllegalArgumentException("The idSpecialist cannot be empty.");
        }
        if (idRoutine == null) {
            throw new IllegalArgumentException("The idRoutine cannot be empty.");
        }
        if (developmentArea == null) {
            throw new IllegalArgumentException("The development area cannot be empty.");
        }
        if (title == null) {
            throw new IllegalArgumentException("The title cannot be empty.");
        }
        if (startDate == null || dueDate == null) {
            throw new IllegalArgumentException("The start date and due date cannot be empty.");
        }
        if (dueDate.isBefore(startDate)) {
            throw new IllegalArgumentException("The due date cannot be before the start date.");
        }
    }

    public void updateSuccessCriterion(String successCriterion) {
        this.successCriterion = successCriterion;
    }

    public String getSuccessCriterion() { return successCriterion; }
    public Long getIdGoal() { return idGoal; }
    public Long getIdPatient() { return idPatient; }
    public Long getIdSpecialist() { return idSpecialist; }
    public Long getIdRoutine() { return idRoutine; }
    public DevelopmentArea getDevelopmentArea() { return developmentArea; }
    public GoalTitle getTitle() { return title; }
    public String getDescription() { return description; }
    public LocalDate getStartDate() { return startDate; }
    public LocalDate getDueDate() { return dueDate; }
    public StateGoal getStatus() { return status; }
}
