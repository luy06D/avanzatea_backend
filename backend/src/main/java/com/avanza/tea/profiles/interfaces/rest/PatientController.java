package com.avanza.tea.profiles.interfaces.rest;

import com.avanza.tea.profiles.application.PatientService;
import com.avanza.tea.profiles.application.PatientService.GuardianRequest;
import com.avanza.tea.profiles.application.PatientService.GuardianView;
import com.avanza.tea.profiles.application.PatientService.PatientRequest;
import com.avanza.tea.profiles.application.PatientService.PatientView;
import com.avanza.tea.profiles.domain.model.enums.StatusPatient;
import com.avanza.tea.profiles.domain.model.enums.SupportLevel;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/patients")
public class PatientController {
    private final PatientService service;

    public PatientController(PatientService service) {
        this.service = service;
    }

    @PostMapping
    public ResponseEntity<PatientView> create(@RequestBody PatientRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.create(request));
    }

    @GetMapping
    public List<PatientView> list(@RequestParam(required = false) String search,
                                  @RequestParam(required = false) SupportLevel supportLevel,
                                  @RequestParam(required = false) StatusPatient status) {
        return service.list(search, supportLevel, status);
    }

    @GetMapping("/{id}")
    public ResponseEntity<PatientView> find(@PathVariable Long id) {
        return ResponseEntity.of(service.find(id));
    }

    @PutMapping("/{id}")
    public ResponseEntity<PatientView> update(@PathVariable Long id, @RequestBody PatientRequest request) {
        return ResponseEntity.of(service.update(id, request));
    }

    @PatchMapping("/{id}/status")
    public ResponseEntity<PatientView> changeStatus(@PathVariable Long id, @RequestBody StatusRequest request) {
        return ResponseEntity.of(service.changeStatus(id, request.status()));
    }

    @GetMapping("/guardians")
    public List<GuardianView> listGuardians() {
        return service.listGuardians();
    }

    @PostMapping("/guardians")
    public ResponseEntity<GuardianView> createGuardian(@RequestBody GuardianRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.createGuardian(request));
    }

    @GetMapping("/guardians/{id}")
    public ResponseEntity<GuardianView> findGuardian(@PathVariable Long id) {
        return ResponseEntity.of(service.findGuardian(id));
    }

    @PutMapping("/guardians/{id}")
    public ResponseEntity<GuardianView> updateGuardian(@PathVariable Long id, @RequestBody GuardianRequest request) {
        return ResponseEntity.of(service.updateGuardian(id, request));
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<String> invalidInput(IllegalArgumentException exception) {
        return ResponseEntity.badRequest().body(exception.getMessage());
    }

    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<String> conflictingData() {
        return ResponseEntity.status(HttpStatus.CONFLICT).body("El perfil ya existe o alguno de sus datos está en uso");
    }

    public record StatusRequest(StatusPatient status) {}
}
