package com.avanza.tea.therapy.infraestructure.persistence.jpa.entities;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;
import java.time.LocalTime;
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Entity
@Table(name = "activity_details")
public class ActivityDetailEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "idactivitydetail")
    private Long idActivityDetail;
    @Column(name = "idroutine", nullable = false)
    private Long idRoutine;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "idroutine", insertable = false, updatable = false)
    private RoutineEntity routine;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "idactividades", nullable = false)
    private ActivityEntity actividad;

    @Column(name = "idactivity", nullable = false)
    private Long legacyActivityId;

    // "order" es palabra reservada en SQL
    @Column(name = "activity_order", nullable = false)
    private Integer activityOrder;
    @Column(name = "start_time", nullable = false)
    private LocalTime startTime;
    @Column(name = "update_date", nullable = false)
    private LocalDateTime updateDate;
    @Column(name = "status", nullable = false, length = 20)
    private String status;
}
