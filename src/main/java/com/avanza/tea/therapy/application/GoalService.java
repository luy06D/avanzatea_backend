package com.avanza.tea.therapy.application;

import com.avanza.tea.therapy.domain.model.aggregates.Goal;
import com.avanza.tea.therapy.domain.model.enums.DevelopmentArea;
import com.avanza.tea.therapy.domain.model.enums.StateGoal;
import com.avanza.tea.therapy.domain.model.valueobjects.GoalTitle;
import com.avanza.tea.therapy.domain.repositories.GoalRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

import static com.avanza.tea.therapy.application.CatalogService.missing;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class GoalService {
    private final GoalRepository goals;
    private final RoutineService routines;

    public List<GoalView> list(Long idPatient, Long idRoutine, StateGoal status, String search) {
        var items = idRoutine != null ? goals.findByRoutineId(idRoutine)
                : idPatient != null ? goals.findByPatientId(idPatient) : goals.findAll();
        return items.stream().filter(item -> idPatient == null || idPatient.equals(item.getIdPatient()))
                .filter(item -> status == null || item.getStatus() == status)
                .filter(item -> CatalogService.matchesSearch(item.getTitle().value(), search)).map(GoalView::from).toList();
    }

    public GoalView find(Long id) {
        return GoalView.from(requireGoal(id));
    }

    @Transactional
    public GoalView save(Long id, GoalRequest request) {
        var routine = routines.find(request.idRoutine());
        if (request.description() != null && request.description().length() > 500) {
            throw new IllegalArgumentException("La descripción admite hasta 500 caracteres.");
        }
        var title = new GoalTitle(request.title());
        Goal goal;
        if (id == null) {
            goal = Goal.createNew(routine.getIdPatient(), routine.getIdSpecialist(), routine.getIdRoutine(),
                    request.developmentArea(), title, request.description(), request.startDate(), request.dueDate());
        } else {
            goal = lockGoal(id);
            goal.updateInfo(routine.getIdPatient(), routine.getIdSpecialist(), routine.getIdRoutine(),
                    request.developmentArea(), title, request.description(), request.startDate(), request.dueDate());
        }
        if (request.successCriterion() != null && request.successCriterion().length() > 500) {
            throw new IllegalArgumentException("El criterio de éxito admite hasta 500 caracteres.");
        }
        goal.updateSuccessCriterion(request.successCriterion());
        return GoalView.from(goals.saveGoal(goal));
    }

    @Transactional
    public GoalView changeStatus(Long id, StateGoal status) {
        if (status == null) throw new IllegalArgumentException("El estado es obligatorio.");
        var goal = lockGoal(id);
        if (goal.getStatus() == status) return GoalView.from(goal);
        switch (status) {
            case PENDING -> goal.active();
            case IN_PROGRESS -> goal.start();
            case ACHIEVED -> goal.achieve();
            case INACTIVE -> goal.inactive();
        }
        return GoalView.from(goals.saveGoal(goal));
    }

    private Goal lockGoal(Long id) {
        return goals.lockById(id).orElseThrow(() -> missing("Meta"));
    }

    private Goal requireGoal(Long id) {
        return goals.findById(id).orElseThrow(() -> missing("Meta"));
    }

    public record GoalRequest(Long idRoutine, DevelopmentArea developmentArea, String title, String description,
                              LocalDate startDate, LocalDate dueDate, String successCriterion) {}
    public record GoalView(Long idGoal, Long idPatient, Long idSpecialist, Long idRoutine,
                           DevelopmentArea developmentArea, String title, String description,
                           LocalDate startDate, LocalDate dueDate, StateGoal status, String successCriterion) {
        static GoalView from(Goal item) {
            return new GoalView(item.getIdGoal(), item.getIdPatient(), item.getIdSpecialist(), item.getIdRoutine(),
                    item.getDevelopmentArea(), item.getTitle().value(), item.getDescription(), item.getStartDate(),
                    item.getDueDate(), item.getStatus(), item.getSuccessCriterion());
        }
    }
}
