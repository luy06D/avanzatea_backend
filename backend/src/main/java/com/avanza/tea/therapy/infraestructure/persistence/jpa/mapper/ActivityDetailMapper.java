package com.avanza.tea.therapy.infraestructure.persistence.jpa.mapper;

import com.avanza.tea.therapy.domain.model.aggregates.ActivityDetail;
import com.avanza.tea.therapy.domain.model.enums.StateActivityDetail;
import com.avanza.tea.therapy.domain.model.valueobjects.ActivityOrder;
import com.avanza.tea.therapy.infraestructure.persistence.jpa.entities.ActivityDetailEntity;
import com.avanza.tea.therapy.infraestructure.persistence.jpa.entities.ActivityEntity;
import org.springframework.stereotype.Component;

@Component
public class ActivityDetailMapper {

    // Dominio -> Entidad / guarda en la BD
    public ActivityDetailEntity toEntity(ActivityDetail detail) {
        ActivityDetailEntity entity = new ActivityDetailEntity();
        entity.setIdActivityDetail(detail.getIdActivityDetail());
        entity.setIdRoutine(detail.getIdRoutine());

        ActivityEntity activityEntity = new ActivityEntity();
        activityEntity.setIdActividades(detail.getIdActivity());
        entity.setActividad(activityEntity);
        entity.setLegacyActivityId(detail.getIdActivity());

        entity.setActivityOrder(detail.getOrder().value());
        entity.setStartTime(detail.getStartTime());
        entity.setUpdateDate(detail.getUpdateDate());
        entity.setStatus(detail.getStatus().name());
        return entity;
    }

    // Entidad -> Dominio
    public ActivityDetail toDomain(ActivityDetailEntity entity) {

        Long idActividades = (entity.getActividad() != null)
                ? entity.getActividad().getIdActividades()
                : null;

        return new ActivityDetail(
                entity.getIdActivityDetail(),
                entity.getIdRoutine(),
                idActividades,
                new ActivityOrder(entity.getActivityOrder()),
                entity.getStartTime(),
                entity.getUpdateDate(),
                StateActivityDetail.valueOf(entity.getStatus())
        );
    }
}
