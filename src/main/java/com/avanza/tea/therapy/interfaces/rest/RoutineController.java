package com.avanza.tea.therapy.interfaces.rest;

import com.avanza.tea.therapy.application.RoutineService;
import com.avanza.tea.therapy.application.RoutineService.RoutineRequest;
import com.avanza.tea.therapy.application.RoutineService.DetailRequest;
import com.avanza.tea.therapy.application.RoutineService.DetailView;
import com.avanza.tea.therapy.domain.model.aggregates.Routine;
import com.avanza.tea.therapy.domain.model.enums.StateActivityDetail;
import com.avanza.tea.therapy.domain.model.enums.StateRoutine;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/routines")
public class RoutineController {
    private final RoutineService service;

    @GetMapping
    public List<Routine> list(@RequestParam(required = false) Long idPatient,
                              @RequestParam(required = false) StateRoutine status,
                              @RequestParam(required = false) String search) {
        return service.list(idPatient, status, search);
    }

    @GetMapping("/{id}")
    public Routine find(@PathVariable Long id) {
        return service.find(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Routine create(@RequestBody RoutineRequest request) {
        return service.create(request);
    }

    @PutMapping("/{id}")
    public Routine update(@PathVariable Long id, @RequestBody RoutineRequest request) {
        return service.update(id, request);
    }

    @PatchMapping("/{id}/status")
    public Routine changeStatus(@PathVariable Long id, @RequestBody StatusRequest request) {
        return service.changeStatus(id, request.status());
    }

    public record StatusRequest(StateRoutine status) {}

    @GetMapping("/{routine}/activities")
    public List<DetailView> listDetails(@PathVariable Long routine) {
        return service.listDetails(routine);
    }

    @GetMapping("/{routine}/activities/{id}")
    public DetailView detail(@PathVariable Long routine, @PathVariable Long id) {
        return service.detail(routine, id);
    }

    @PostMapping("/{routine}/activities")
    @ResponseStatus(HttpStatus.CREATED)
    public DetailView createDetail(@PathVariable Long routine, @RequestBody DetailRequest request) {
        return service.saveDetail(routine, null, request);
    }

    @PutMapping("/{routine}/activities/{id}")
    public DetailView updateDetail(@PathVariable Long routine, @PathVariable Long id, @RequestBody DetailRequest request) {
        return service.saveDetail(routine, id, request);
    }

    @PatchMapping("/{routine}/activities/{id}/status")
    public DetailView changeDetailStatus(@PathVariable Long routine, @PathVariable Long id,
                                         @RequestBody DetailStatusRequest request) {
        return service.changeDetailStatus(routine, id, request.status());
    }

    public record DetailStatusRequest(StateActivityDetail status) {}
}
