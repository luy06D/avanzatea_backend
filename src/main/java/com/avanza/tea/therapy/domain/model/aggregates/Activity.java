package com.avanza.tea.therapy.domain.model.aggregates;

import com.avanza.tea.therapy.domain.model.enums.CategoryActivity;
import com.avanza.tea.therapy.domain.model.enums.StatusActivity;
import com.avanza.tea.therapy.domain.model.valueobjects.DurationActivity;
import com.avanza.tea.therapy.domain.model.valueobjects.NameActivity;
import lombok.Getter;

@Getter
public class Activity {

    private Long idActividades;
    private Long idPictograma; // Referencia al Aggregate Pictograma por ID
    private NameActivity name;
    private DurationActivity duration;
    private CategoryActivity category;
    private String horarioSugerido;
    private String descripcion;
    private StatusActivity status;

    public Activity(Long idActividades, Long idPictograma, NameActivity name,
                     DurationActivity duration, CategoryActivity category,
                     String horarioSugerido, String descripcion, StatusActivity status) {
        
        if (idActividades == null && idPictograma == null) {
            throw new IllegalArgumentException("La actividad debe estar asociada a un pictograma");
        }
        if (category == null) {
            throw new IllegalArgumentException("La categoría es obligatoria");
        }
        if (status == null) {
            throw new IllegalArgumentException("El estado es obligatorio");
        }

        this.idActividades = idActividades;
        this.idPictograma = idPictograma;
        this.name = name;
        this.duration = duration;
        this.category = category;
        this.horarioSugerido = horarioSugerido;
        this.descripcion = descripcion;
        this.status = status;
    }

    // Métodos de negocio para modificar el estado
    public void desactivar() {
        this.status = StatusActivity.INACTIVO;
    }

    public void activar() {
        this.status = StatusActivity.ACTIVO;
    }
}
