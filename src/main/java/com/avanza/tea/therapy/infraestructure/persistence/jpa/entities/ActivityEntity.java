package com.avanza.tea.therapy.infraestructure.persistence.jpa.entities;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "ACTIVIDADES")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class ActivityEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "idactividades")
    private Long idActividades;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "idpictograma", referencedColumnName = "idpictograma")
    private PictogramaEntity pictograma;

    @Column(name = "nombre", nullable = false, length = 100)
    private String nombre;

    @Column(name = "duracion")
    private String duracion;

    @Column(name = "categoria")
    private String categoria;

    @Column(name = "horario_sugerido")
    private String horarioSugerido;

    @Column(name = "descripcion")
    private String descripcion;

    @Column(name = "estado")
    private String estado;
}