package com.avanza.tea.therapy.domain.model.aggregates;

import com.avanza.tea.therapy.domain.model.enums.StateActivityDetail;
import com.avanza.tea.therapy.domain.model.valueobjects.ActivityOrder;

import java.time.LocalDateTime;
import java.time.LocalTime;

// Actividad dentro de una rutina (tabla DETALLE_ACTIVIDADES).
// Rutina y Actividad son de otros agregados: solo se guarda su ID.
public class ActivityDetail {
    private Long idActivityDetail;
    private Long idRoutine;
    private Long idActivity;
    private ActivityOrder order;
    private LocalTime startTime;
    private LocalDateTime updateDate;
    private StateActivityDetail status;

    public ActivityDetail(Long idActivityDetail, Long idRoutine, Long idActivity, ActivityOrder order,
                          LocalTime startTime, LocalDateTime updateDate, StateActivityDetail status) {
        this.idActivityDetail = idActivityDetail;
        this.idRoutine = idRoutine;
        this.idActivity = idActivity;
        this.order = order;
        this.startTime = startTime;
        this.updateDate = updateDate;
        this.status = status;
    }

    // Crear detalle sin ID
    public static ActivityDetail createNew(Long idRoutine, Long idActivity, ActivityOrder order, LocalTime startTime) {
        validate(idRoutine, idActivity, order, startTime);
        return new ActivityDetail(null, idRoutine, idActivity, order, startTime,
                LocalDateTime.now(), StateActivityDetail.ACTIVE);
    }

    // Actualizar detalle (la rutina no cambia)
    public void updateInfo(Long idActivity, ActivityOrder order, LocalTime startTime) {
        validate(this.idRoutine, idActivity, order, startTime);
        this.idActivity = idActivity;
        this.order = order;
        this.startTime = startTime;
        this.updateDate = LocalDateTime.now();
    }

    // Dar de baja
    public void inactive() {
        if (this.status == StateActivityDetail.INACTIVE) {
            throw new IllegalStateException("The activity detail is already inactive.");
        }
        this.status = StateActivityDetail.INACTIVE;
        this.updateDate = LocalDateTime.now();
    }

    // Activar
    public void active() {
        if (this.status == StateActivityDetail.ACTIVE) {
            throw new IllegalStateException("The activity detail is already active.");
        }
        this.status = StateActivityDetail.ACTIVE;
        this.updateDate = LocalDateTime.now();
    }

    private static void validate(Long idRoutine, Long idActivity, ActivityOrder order, LocalTime startTime) {
        if (idRoutine == null) {
            throw new IllegalArgumentException("The idRoutine cannot be empty.");
        }
        if (idActivity == null) {
            throw new IllegalArgumentException("The idActivity cannot be empty.");
        }
        if (order == null) {
            throw new IllegalArgumentException("The order cannot be empty.");
        }
        if (startTime == null) {
            throw new IllegalArgumentException("The start time cannot be empty.");
        }
    }

    public Long getIdActivityDetail() { return idActivityDetail; }
    public Long getIdRoutine() { return idRoutine; }
    public Long getIdActivity() { return idActivity; }
    public ActivityOrder getOrder() { return order; }
    public LocalTime getStartTime() { return startTime; }
    public LocalDateTime getUpdateDate() { return updateDate; }
    public StateActivityDetail getStatus() { return status; }
}
