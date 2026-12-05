package com.avanza.tea.profiles.infraestructure.persistence.jpa.entities;

import jakarta.persistence.*;
import lombok.*;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Entity
@Table(name = "guardians")
public class GuardianEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "idguardian")
    private Long idguardian;
    // Relacion con Person
    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "idperson", nullable = false,
            foreignKey = @ForeignKey(name = "fk_guardian_per"))
    private PersonEntity person;
    @Column(name = "relationship", nullable = false, length = 30)
    private String relationship;
    @Column(name = "dni", nullable = false, unique = true, length = 8)
    private String dni;
    @Column(name = "address", nullable = true, length = 150)
    private String address;
}
