package com.avanza.tea.therapy.infraestructure.persistence.jpa.entities;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "pictogramas")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class PictogramaEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "idpictograma")
    private Long idPictograma;

    @Column(name = "name", nullable = false, length = 40)
    private String name;

    @Column(name = "category", nullable = false)
    private String category;

    @Column(name = "img_url", nullable = false)
    private String imgUrl;
}