package com.avanza.tea.therapy.infraestructure.persistence.jpa.mapper;

import com.avanza.tea.profiles.infraestructure.persistence.jpa.entities.GuardianEntity;
import com.avanza.tea.therapy.domain.model.aggregates.Routine;
import com.avanza.tea.therapy.domain.model.enums.StateRoutine;
import com.avanza.tea.therapy.infraestructure.persistence.jpa.entities.RoutineEntity;
import org.springframework.stereotype.Component;

import java.time.DayOfWeek;
import java.util.Arrays;
import java.util.Set;
import java.util.stream.Collectors;

@Component
public class RoutineMapper {

    //Dominio -> Entidad / guarda en la BD
    public RoutineEntity toEntity(Routine routine){
        RoutineEntity routineEntity = new RoutineEntity();
        routineEntity.setIdroutine(routine.getIdRoutine());
        routineEntity.setIdpatient(routine.getIdPatient());

        GuardianEntity guardianEntity = new GuardianEntity();
        guardianEntity.setIdguardian(routine.getIdGuardian());
        routineEntity.setGuardian(guardianEntity);

        routineEntity.setIdspecialist(routine.getIdSpecialist());
        routineEntity.setName(routine.getName());
        routineEntity.setRegistrationdate(routine.getRegistrationDate());
        routineEntity.setStartdate(routine.getStartDate());
        routineEntity.setDescription(routine.getDescription());
        routineEntity.setStatus(routine.getStatus().name());

        routineEntity.setStartTime(routine.getStartTime());
        routineEntity.setActiveDays(routine.getActiveDays().isEmpty() ? null
                : routine.getActiveDays().stream().sorted().map(DayOfWeek::name).collect(Collectors.joining(",")));
        routineEntity.setTransitionNoticeMinutes(routine.getTransitionNoticeMinutes());
        return routineEntity;
    }

    //Entidad -> Dominio
    public Routine toDomain(RoutineEntity routineEntity){
        Long idGuardian = (routineEntity.getGuardian() != null)
                ? routineEntity.getGuardian().getIdguardian()
                : null;

        var routine = new Routine(
                routineEntity.getIdroutine(),
                routineEntity.getIdpatient(),
                idGuardian,
                routineEntity.getIdspecialist(),
                routineEntity.getName(),
                routineEntity.getRegistrationdate(),
                routineEntity.getStartdate(),
                routineEntity.getDescription(),
                StateRoutine.valueOf(routineEntity.getStatus())
        );
        var days = routineEntity.getActiveDays() == null ? Set.<DayOfWeek>of()
                : Arrays.stream(routineEntity.getActiveDays().split(",")).map(DayOfWeek::valueOf)
                        .collect(Collectors.toSet());
        routine.updateSchedule(routineEntity.getStartTime(), days,
                routineEntity.getTransitionNoticeMinutes());
        return routine;
    }

}
