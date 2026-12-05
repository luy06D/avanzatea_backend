package com.avanza.tea.therapy.infraestructure.persistence.jpa.entities;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDate;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "activity_executions", uniqueConstraints =
        @UniqueConstraint(name = "uk_execution_detail_date", columnNames = {"idactivitydetail", "execution_date"}))
public class ActivityExecutionEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long idExecution;

    @Column(name = "idactivitydetail", nullable = false)
    private Long idActivityDetail;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "idactivitydetail", insertable = false, updatable = false)
    private ActivityDetailEntity detail;

    @Column(name = "execution_date", nullable = false)
    private LocalDate executionDate;

    @Column(nullable = false)
    private boolean completed;
}
