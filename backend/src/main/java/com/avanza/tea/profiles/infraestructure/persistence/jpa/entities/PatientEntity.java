package com.avanza.tea.profiles.infraestructure.persistence.jpa.entities;


import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDate;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Entity
@Table(name = "patients")
public class PatientEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "idpatient")
    private Long idpatient;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "idperson", nullable = false,
    foreignKey =  @ForeignKey(name = "fk_patient_per"))
    private PersonEntity person;

    @Column(name = "birthDate", nullable = false)
    private LocalDate birthDate;
    @Column(name = "gender", nullable = false)
    private String gender;
    @Column(name = "supportLevel", nullable = false)
    private String supportLevel;
    @Column(name = "registrationDate" , nullable = false )
    private LocalDate registrationDate;
    @Column(name = "status", nullable = false)
    private String status;

    private LocalDate diagnosisDate;
    @Column(length = 2000)
    private String observations;
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "idguardian")
    private GuardianEntity guardian;
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "idspecialist")
    private SpecialistEntity specialist;
}
