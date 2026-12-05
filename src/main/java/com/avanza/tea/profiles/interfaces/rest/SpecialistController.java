package com.avanza.tea.profiles.interfaces.rest;

import com.avanza.tea.profiles.application.SpecialistService;
import com.avanza.tea.profiles.application.SpecialistService.SpecialistRequest;
import com.avanza.tea.profiles.application.SpecialistService.SpecialistView;
import com.avanza.tea.profiles.domain.model.enums.SpecialistStatus;
import com.avanza.tea.profiles.domain.model.enums.SpecialistType;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/specialists")
public class SpecialistController {
    private final SpecialistService service;

    public SpecialistController(SpecialistService service) {
        this.service = service;
    }

    @PostMapping
    public ResponseEntity<SpecialistView> create(@RequestBody SpecialistRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.create(request));
    }

    @GetMapping
    public List<SpecialistView> list(@RequestParam(required = false) SpecialistType specialty,
                                     @RequestParam(required = false) SpecialistStatus status) {
        return service.list(specialty, status);
    }

    @GetMapping("/{id}")
    public ResponseEntity<SpecialistView> find(@PathVariable Long id) {
        return ResponseEntity.of(service.find(id));
    }

    @PutMapping("/{id}")
    public ResponseEntity<SpecialistView> update(@PathVariable Long id, @RequestBody SpecialistRequest request) {
        return ResponseEntity.of(service.update(id, request));
    }

    @PatchMapping("/{id}/status")
    public ResponseEntity<SpecialistView> changeStatus(@PathVariable Long id, @RequestBody StatusRequest request) {
        return ResponseEntity.of(service.changeStatus(id, request.status()));
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<String> invalidInput(IllegalArgumentException exception) {
        return ResponseEntity.badRequest().body(exception.getMessage());
    }

    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<String> conflictingData() {
        return ResponseEntity.status(HttpStatus.CONFLICT).body("El perfil ya existe o alguno de sus datos está en uso");
    }

    public record StatusRequest(SpecialistStatus status) {}
}
