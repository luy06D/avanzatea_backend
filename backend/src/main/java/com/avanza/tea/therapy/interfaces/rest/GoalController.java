package com.avanza.tea.therapy.interfaces.rest;

import com.avanza.tea.therapy.application.GoalService;
import com.avanza.tea.therapy.application.GoalService.GoalRequest;
import com.avanza.tea.therapy.application.GoalService.GoalView;
import com.avanza.tea.therapy.domain.model.enums.StateGoal;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/goals")
public class GoalController {
    private final GoalService service;

    @GetMapping
    public List<GoalView> list(@RequestParam(required = false) Long idPatient,
                               @RequestParam(required = false) Long idRoutine,
                               @RequestParam(required = false) StateGoal status,
                               @RequestParam(required = false) String search) {
        return service.list(idPatient, idRoutine, status, search);
    }

    @GetMapping("/{id}")
    public GoalView find(@PathVariable Long id) {
        return service.find(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public GoalView create(@RequestBody GoalRequest request) {
        return service.save(null, request);
    }

    @PutMapping("/{id}")
    public GoalView update(@PathVariable Long id, @RequestBody GoalRequest request) {
        return service.save(id, request);
    }

    @PatchMapping("/{id}/status")
    public GoalView changeStatus(@PathVariable Long id, @RequestBody StatusRequest request) {
        return service.changeStatus(id, request.status());
    }

    public record StatusRequest(StateGoal status) {}

}
