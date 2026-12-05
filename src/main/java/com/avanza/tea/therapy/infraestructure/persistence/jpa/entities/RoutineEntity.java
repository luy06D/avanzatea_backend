package com.avanza.tea.therapy.infraestructure.persistence.jpa.entities;

import com.avanza.tea.profiles.infraestructure.persistence.jpa.entities.GuardianEntity;
import com.avanza.tea.profiles.infraestructure.persistence.jpa.entities.PatientEntity;
import com.avanza.tea.profiles.infraestructure.persistence.jpa.entities.SpecialistEntity;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDate;
import java.time.LocalTime;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Entity
@Table(name = "routines")
public class RoutineEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "idroutine")
    private Long idroutine;
    @Column(name = "idpatient", nullable = false)
    private Long idpatient;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "idpatient", insertable = false, updatable = false)
    private PatientEntity patient;
    // Relacion con Guardian
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "idguardian", nullable = false,
            foreignKey = @ForeignKey(name = "fk_routine_gua"))
    private GuardianEntity guardian;
    @Column(name = "idspecialist", nullable = false)
    private Long idspecialist;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "idspecialist", insertable = false, updatable = false)
    private SpecialistEntity specialist;
    @Column(name = "name", nullable = false, length = 100)
    private String name;
    @Column(name = "registrationdate", nullable = false)
    private LocalDate registrationdate;
    @Column(name = "startdate", nullable = false)
    private LocalDate startdate;
    @Column(name = "description", nullable = true, length = 255)
    private String description;
    @Column(name = "status", nullable = false, length = 20)
    private String status;

    @Column(name = "start_time")
    private LocalTime startTime;
    @Column(name = "active_days", length = 70)
    private String activeDays;
    @Column(name = "transition_notice_minutes")
    private Integer transitionNoticeMinutes;
}
