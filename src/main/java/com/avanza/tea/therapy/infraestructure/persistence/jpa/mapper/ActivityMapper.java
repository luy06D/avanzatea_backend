package com.avanza.tea.therapy.infraestructure.persistence.jpa.mapper;

import com.avanza.tea.therapy.domain.model.aggregates.Activity;
import com.avanza.tea.therapy.domain.model.enums.CategoryActivity;
import com.avanza.tea.therapy.domain.model.enums.StatusActivity;
import com.avanza.tea.therapy.domain.model.valueobjects.DurationActivity;
import com.avanza.tea.therapy.domain.model.valueobjects.NameActivity;
import com.avanza.tea.therapy.infraestructure.persistence.jpa.entities.ActivityEntity;
import com.avanza.tea.therapy.infraestructure.persistence.jpa.entities.PictogramaEntity;
import org.springframework.stereotype.Component;

@Component

public class ActivityMapper {

    public Activity toDomain(ActivityEntity entity) {
        if (entity == null) return null;

        // Se usa '!=' para verificar si el pictograma no es nulo
        Long idPictograma = (entity.getPictograma() != null) ? entity.getPictograma().getIdPictograma() : null;

        return new Activity(
            entity.getIdActividades(),
            idPictograma,
            new NameActivity(entity.getNombre()),
            new DurationActivity(entity.getDuracion()),
            CategoryActivity.valueOf(entity.getCategoria()),
            entity.getHorarioSugerido(),
            entity.getDescripcion(),
            StatusActivity.valueOf(entity.getEstado())
        );
    }

    public ActivityEntity toEntity(Activity domain) {
        if (domain == null) return null;

        PictogramaEntity pictogramaEntity = null;
        if (domain.getIdPictograma() != null) {
            pictogramaEntity = new PictogramaEntity();
            pictogramaEntity.setIdPictograma(domain.getIdPictograma());
        }

        return new ActivityEntity(
            domain.getIdActividades(),
            pictogramaEntity,
            domain.getName().value(),         // Extrae el String de NameActivity
            domain.getDuration().value(),     // Extrae el String de DurationActivity
            domain.getCategory().name(),      // Convierte CategoryActivity a String
            domain.getHorarioSugerido(),
            domain.getDescripcion(),
            domain.getStatus().name()         // Convierte StatusActivity a String
        );
    }
}
