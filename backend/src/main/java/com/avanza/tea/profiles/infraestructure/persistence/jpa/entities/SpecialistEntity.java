package com.avanza.tea.profiles.infraestructure.persistence.jpa.entities;


import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDate;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Entity
@Table(name = "specialist")
public class SpecialistEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "idspecialist")
    private Long idspecialist;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "idperson", nullable = false,
    foreignKey = @ForeignKey(name = "fk_specialist_per"))
    private PersonEntity person;

    @Column(name = "specialty", nullable = false)
    private String specialty;
    @Column(name = "collegiateNumber", nullable = false, unique = true, length = 10)
    private String collegiateNumber;
    @Column(name = "registrationDate", nullable = false)
    private LocalDate registrationDate;
    @Column(name = "status", nullable = false)
    private String status;

}
