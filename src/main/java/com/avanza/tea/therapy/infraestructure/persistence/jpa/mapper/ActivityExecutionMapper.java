package com.avanza.tea.therapy.infraestructure.persistence.jpa.mapper;

import com.avanza.tea.therapy.domain.model.aggregates.ActivityExecution;
import com.avanza.tea.therapy.infraestructure.persistence.jpa.entities.ActivityExecutionEntity;
import org.springframework.stereotype.Component;

@Component
public class ActivityExecutionMapper {
    public ActivityExecutionEntity toEntity(ActivityExecution item) {
        return new ActivityExecutionEntity(item.idExecution(), item.idActivityDetail(), null,
                item.executionDate(), item.completed());
    }

    public ActivityExecution toDomain(ActivityExecutionEntity item) {
        return new ActivityExecution(item.getIdExecution(), item.getIdActivityDetail(), item.getExecutionDate(),
                item.isCompleted());
    }
}
