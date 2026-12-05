package com.avanza.tea.therapy.domain.model.aggregates;

import com.avanza.tea.therapy.domain.model.enums.StateRoutine;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.Set;

public class Routine {
    private Long idRoutine;
    private Long idPatient;
    private Long idGuardian;
    private Long idSpecialist;
    private String name;
    private LocalDate registrationDate;
    private LocalDate startDate;
    private String description;
    private StateRoutine status;
    private LocalTime startTime;
    private Set<DayOfWeek> activeDays = Set.of();
    private Integer transitionNoticeMinutes;

    public Routine(Long idRoutine, Long idPatient, Long idGuardian, Long idSpecialist, String name,
                   LocalDate registrationDate, LocalDate startDate, String description, StateRoutine status) {
        this.idRoutine = idRoutine;
        this.idPatient = idPatient;
        this.idGuardian = idGuardian;
        this.idSpecialist = idSpecialist;
        this.name = name;
        this.registrationDate = registrationDate;
        this.startDate = startDate;
        this.description = description;
        this.status = status;
    }

    // Crear routine sin ID
    public static Routine createNew(Long idPatient, Long idGuardian, Long idSpecialist,
                                    String name, LocalDate startDate, String description) {
        if (idPatient == null || idGuardian == null || idSpecialist == null) {
            throw new IllegalArgumentException("The patient, guardian and specialist are mandatory.");
        }
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("The name cannot be empty.");
        }
        if (startDate == null) {
            throw new IllegalArgumentException("The start date cannot be empty.");
        }
        return new Routine(null, idPatient, idGuardian, idSpecialist, name,
                LocalDate.now(), startDate, description, StateRoutine.ACTIVE);
    }

    // Update routine
    public void updateInfo(String name, LocalDate startDate, String description) {
        if (name == null || name.trim().isEmpty() || startDate == null) {
            throw new IllegalArgumentException("Complete los campos obligatorios");
        }
        this.name = name;
        this.startDate = startDate;
        this.description = description;
    }

    // Dar de baja una rutina
    public void inactiveRoutine() {
        if (this.status == StateRoutine.INACTIVE) {
            throw new IllegalStateException("The routine is already inactive.");
        }
        this.status = StateRoutine.INACTIVE;
    }

    // Activar rutina
    public void activeRoutine() {
        this.status = StateRoutine.ACTIVE;
    }

    public void updateSchedule(LocalTime startTime, Set<DayOfWeek> activeDays, Integer transitionNoticeMinutes) {
        this.startTime = startTime;
        this.activeDays = activeDays == null ? Set.of() : Set.copyOf(activeDays);
        this.transitionNoticeMinutes = transitionNoticeMinutes;
    }

    public LocalTime getStartTime() { return startTime; }
    public Set<DayOfWeek> getActiveDays() { return activeDays; }
    public Integer getTransitionNoticeMinutes() { return transitionNoticeMinutes; }

    public Long getIdRoutine() {
        return idRoutine;
    }

    public Long getIdPatient() {
        return idPatient;
    }

    public Long getIdGuardian() {
        return idGuardian;
    }

    public Long getIdSpecialist() {
        return idSpecialist;
    }

    public String getName() {
        return name;
    }

    public LocalDate getRegistrationDate() {
        return registrationDate;
    }

    public LocalDate getStartDate() {
        return startDate;
    }

    public String getDescription() {
        return description;
    }

    public StateRoutine getStatus() {
        return status;
    }
}
