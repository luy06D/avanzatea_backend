package com.avanza.tea.therapy.application;

import com.avanza.tea.profiles.domain.repositories.PatientRepository;
import com.avanza.tea.therapy.domain.model.aggregates.ActivityDetail;
import com.avanza.tea.therapy.domain.model.aggregates.Routine;
import com.avanza.tea.therapy.domain.model.enums.StateActivityDetail;
import com.avanza.tea.therapy.domain.model.enums.StateRoutine;
import com.avanza.tea.therapy.domain.model.enums.StatusActivity;
import com.avanza.tea.therapy.domain.model.valueobjects.ActivityOrder;
import com.avanza.tea.therapy.domain.repositories.ActivityDetailRepository;
import com.avanza.tea.therapy.domain.repositories.ActivityExecutionRepository;
import com.avanza.tea.therapy.domain.repositories.RoutineRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;
import java.util.Set;
import java.util.Objects;

import static com.avanza.tea.therapy.application.CatalogService.missing;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class RoutineService {
    private final RoutineRepository routines;
    private final ActivityDetailRepository details;
    private final ActivityExecutionRepository executions;
    private final PatientRepository patients;
    private final CatalogService catalog;

    public List<Routine> list(Long idPatient, StateRoutine status, String search) {
        return (idPatient == null ? routines.findAll() : routines.findByIdPatient(idPatient))
                .stream().filter(routine -> status == null || routine.getStatus() == status)
                .filter(routine -> CatalogService.matchesSearch(routine.getName(), search)).toList();
    }

    public Routine find(Long id) {
        if (id == null) throw new IllegalArgumentException("La rutina es obligatoria.");
        return routines.findById(id).orElseThrow(() -> missing("Rutina"));
    }

    @Transactional
    public Routine create(RoutineRequest request) {
        validateText(request);
        if (request.idPatient() == null) throw new IllegalArgumentException("El paciente es obligatorio.");
        var patient = patients.findById(request.idPatient()).orElseThrow(() -> missing("Paciente"));
        if (patient.getIdGuardian() == null || patient.getIdSpecialist() == null) {
            throw new IllegalArgumentException("Asigna un representante y un especialista al paciente antes de crear su rutina.");
        }
        var routine = Routine.createNew(patient.getIdPatient(), patient.getIdGuardian(),
                patient.getIdSpecialist(), request.name().strip(), request.startDate(), request.description());
        applySchedule(routine, request);
        return routines.saveRoutine(routine);
    }

    @Transactional
    public Routine update(Long id, RoutineRequest request) {
        validateText(request);
        var routine = lock(id);
        if (request.idPatient() != null && !request.idPatient().equals(routine.getIdPatient())) {
            throw new IllegalArgumentException("El paciente de la rutina es fijo.");
        }
        routine.updateInfo(request.name().strip(), request.startDate(), request.description());
        applySchedule(routine, request);
        return routines.saveRoutine(routine);
    }

    @Transactional
    public Routine changeStatus(Long id, StateRoutine status) {
        if (status == null) throw new IllegalArgumentException("El estado es obligatorio.");
        var routine = lock(id);
        if (routine.getStatus() == status) return routine;
        if (status == StateRoutine.ACTIVE) routine.activeRoutine();
        else routine.inactiveRoutine();
        return routines.saveRoutine(routine);
    }

    public List<DetailView> listDetails(Long idRoutine) {
        find(idRoutine);
        return details.findByRoutineId(idRoutine).stream().map(DetailView::from).toList();
    }

    public DetailView detail(Long routine, Long id) {
        return DetailView.from(requireDetail(routine, id));
    }

    @Transactional
    public DetailView saveDetail(Long idRoutine, Long id, DetailRequest request) {
        lock(idRoutine);
        var detail = id == null ? null : requireDetail(idRoutine, id);
        var activity = catalog.requireActivity(request.idActivity());
        if (detail != null && !detail.getIdActivity().equals(request.idActivity()) && executions.existsForDetail(id)) {
            throw new IllegalStateException("El detalle ya tiene ejecuciones. Crea otro detalle para cambiar de actividad.");
        }
        if (request.activityOrder() == null) throw new IllegalArgumentException("El orden es obligatorio.");
        var order = new ActivityOrder(request.activityOrder());
        if (detail == null || detail.getStatus() == StateActivityDetail.ACTIVE) {
            if (activity.getStatus() != StatusActivity.ACTIVO
                    && (detail == null || !activity.getIdActividades().equals(detail.getIdActivity()))) {
                throw new IllegalStateException("Selecciona una actividad activa.");
            }
            requireAvailableOrder(idRoutine, id, order);
        }
        if (detail == null) detail = ActivityDetail.createNew(idRoutine, request.idActivity(), order, request.startTime());
        else detail.updateInfo(request.idActivity(), order, request.startTime());
        return DetailView.from(details.saveActivityDetail(detail));
    }

    @Transactional
    public DetailView changeDetailStatus(Long idRoutine, Long id, StateActivityDetail status) {
        if (status == null) throw new IllegalArgumentException("El estado es obligatorio.");
        lock(idRoutine);
        var detail = requireDetail(idRoutine, id);
        if (detail.getStatus() == status) return DetailView.from(detail);
        if (status == StateActivityDetail.ACTIVE) {
            requireAvailableOrder(idRoutine, id, detail.getOrder());
            if (catalog.requireActivity(detail.getIdActivity()).getStatus() != StatusActivity.ACTIVO) {
                throw new IllegalStateException("La actividad está inactiva.");
            }
            detail.active();
        } else detail.inactive();
        return DetailView.from(details.saveActivityDetail(detail));
    }

    Routine lock(Long id) {
        return routines.lockById(id).orElseThrow(() -> missing("Rutina"));
    }

    ActivityDetail requireDetail(Long routine, Long id) {
        return details.findById(id).filter(detail -> routine.equals(detail.getIdRoutine()))
                .orElseThrow(() -> missing("Detalle de actividad"));
    }

    private void requireAvailableOrder(Long routine, Long id, ActivityOrder order) {
        if (details.findByRoutineId(routine).stream().anyMatch(item -> !Objects.equals(item.getIdActivityDetail(), id)
                && item.getStatus() == StateActivityDetail.ACTIVE && item.getOrder().equals(order))) {
            throw new IllegalStateException("La rutina ya tiene una actividad activa en ese orden.");
        }
    }

    private static void validateText(RoutineRequest request) {
        if (request.name() == null || request.name().isBlank() || request.name().strip().length() > 100
                || request.description() != null && request.description().length() > 255) {
            throw new IllegalArgumentException("Ingresa un nombre de hasta 100 caracteres y una descripción de hasta 255.");
        }
    }

    private static void applySchedule(Routine routine, RoutineRequest request) {
        var notice = request.transitionNoticeMinutes();
        if (notice != null && (notice < 0 || notice > 1440)) {
            throw new IllegalArgumentException("El aviso de transición debe estar entre 0 y 1440 minutos.");
        }
        if (request.activeDays() != null && request.activeDays().stream().anyMatch(Objects::isNull)) {
            throw new IllegalArgumentException("Los días activos deben ser válidos.");
        }
        routine.updateSchedule(request.startTime(), request.activeDays(), notice);
    }

    public record RoutineRequest(Long idPatient, String name, LocalDate startDate, String description,
                                 LocalTime startTime, Set<DayOfWeek> activeDays, Integer transitionNoticeMinutes) {}
    public record DetailRequest(Long idActivity, Integer activityOrder, LocalTime startTime) {}
    public record DetailView(Long idActivityDetail, Long idRoutine, Long idActivity, Integer activityOrder,
                             LocalTime startTime, LocalDateTime updateDate, StateActivityDetail status) {
        static DetailView from(ActivityDetail item) {
            return new DetailView(item.getIdActivityDetail(), item.getIdRoutine(), item.getIdActivity(),
                    item.getOrder().value(), item.getStartTime(), item.getUpdateDate(), item.getStatus());
        }
    }
}
