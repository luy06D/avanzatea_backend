package com.avanza.tea.therapy.infraestructure.persistence.jpa.mapper;

import com.avanza.tea.therapy.domain.model.aggregates.Goal;
import com.avanza.tea.therapy.domain.model.enums.DevelopmentArea;
import com.avanza.tea.therapy.domain.model.enums.StateGoal;
import com.avanza.tea.therapy.domain.model.valueobjects.GoalTitle;
import com.avanza.tea.therapy.infraestructure.persistence.jpa.entities.GoalEntity;
import org.springframework.stereotype.Component;

@Component
public class GoalMapper {

    // Dominio -> Entidad / guarda en la BD
    public GoalEntity toEntity(Goal goal) {
        GoalEntity entity = new GoalEntity();
        entity.setIdGoal(goal.getIdGoal());
        entity.setIdPatient(goal.getIdPatient());
        entity.setIdSpecialist(goal.getIdSpecialist());
        entity.setIdRoutine(goal.getIdRoutine());
        entity.setDevelopmentArea(goal.getDevelopmentArea().name());
        entity.setTitle(goal.getTitle().value());
        entity.setDescription(goal.getDescription());
        entity.setSuccessCriterion(goal.getSuccessCriterion());
        entity.setStartDate(goal.getStartDate());
        entity.setDueDate(goal.getDueDate());
        entity.setStatus(goal.getStatus().name());
        return entity;
    }

    // Entidad -> Dominio
    public Goal toDomain(GoalEntity entity) {
        var goal = new Goal(
                entity.getIdGoal(),
                entity.getIdPatient(),
                entity.getIdSpecialist(),
                entity.getIdRoutine(),
                DevelopmentArea.valueOf(entity.getDevelopmentArea()),
                new GoalTitle(entity.getTitle()),
                entity.getDescription(),
                entity.getStartDate(),
                entity.getDueDate(),
                StateGoal.valueOf(entity.getStatus())
        );
        goal.updateSuccessCriterion(entity.getSuccessCriterion());
        return goal;
    }
}
