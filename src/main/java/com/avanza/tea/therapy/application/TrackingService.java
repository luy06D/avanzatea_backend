package com.avanza.tea.therapy.application;

import com.avanza.tea.profiles.domain.repositories.PatientRepository;
import com.avanza.tea.therapy.application.GoalService.GoalView;
import com.avanza.tea.therapy.application.RoutineService.DetailView;
import com.avanza.tea.therapy.domain.model.aggregates.ActivityExecution;
import com.avanza.tea.therapy.domain.model.aggregates.Routine;
import com.avanza.tea.therapy.domain.model.enums.StateActivityDetail;
import com.avanza.tea.therapy.domain.model.enums.StateGoal;
import com.avanza.tea.therapy.domain.model.enums.StateRoutine;
import com.avanza.tea.therapy.domain.repositories.ActivityExecutionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.ZoneId;
import java.util.List;

import static com.avanza.tea.therapy.application.CatalogService.missing;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class TrackingService {
    private final PatientRepository patients;
    private final RoutineService routines;
    private final GoalService goals;
    private final ActivityExecutionRepository executions;

    public TrackingView summary(Long patient, LocalDate from, LocalDate to) {
        patients.findById(patient).orElseThrow(() -> missing("Paciente"));
        LocalDate end = to == null ? today() : to;
        LocalDate start = from == null ? end.minusDays(6) : from;
        if (start.isAfter(end)) throw new IllegalArgumentException("El rango de fechas no es válido.");
        var registrations = executions.list(patient, start, end);
        var assignments = routines.list(patient, null, null).stream()
                .map(routine -> new Assignment(routine, routines.listDetails(routine.getIdRoutine()))).toList();
        var targets = goals.list(patient, null, null, null);
        return new TrackingView(start, end, assignments, targets, registrations,
                registrations.stream().filter(ActivityExecution::completed).count(),
                targets.stream().filter(goal -> goal.status() == StateGoal.ACHIEVED).count());
    }

    @Transactional
    public ActivityExecution record(Long routineId, Long detailId, LocalDate date, ExecutionRequest request) {
        var routine = routines.lock(routineId);
        var detail = routines.requireDetail(routineId, detailId);
        if (date.isBefore(routine.getStartDate()) || date.isAfter(today()) || request.completed() == null) {
            throw new IllegalArgumentException("Indica un resultado y una fecha válida para la rutina.");
        }
        var existing = executions.find(detailId, date);
        if (existing.isEmpty() && (routine.getStatus() != StateRoutine.ACTIVE
                || detail.getStatus() != StateActivityDetail.ACTIVE)) {
            throw new IllegalStateException("La rutina y el detalle deben estar activos para registrar una ejecución nueva.");
        }
        if (existing.isEmpty() && !routine.getActiveDays().isEmpty()
                && !routine.getActiveDays().contains(date.getDayOfWeek())) {
            throw new IllegalArgumentException("La fecha no corresponde a un día activo de la rutina.");
        }
        return executions.save(new ActivityExecution(existing.map(ActivityExecution::idExecution).orElse(null),
                detailId, date, request.completed()));
    }

    private static LocalDate today() {
        return LocalDate.now(ZoneId.of("America/Lima"));
    }

    public record ExecutionRequest(Boolean completed) {}
    public record Assignment(Routine routine, List<DetailView> details) {}
    public record TrackingView(LocalDate from, LocalDate to, List<Assignment> assignments, List<GoalView> goals,
                               List<ActivityExecution> executions, long completedActivities, long achievedGoals) {}
}
