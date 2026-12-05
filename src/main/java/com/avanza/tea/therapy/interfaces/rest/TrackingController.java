package com.avanza.tea.therapy.interfaces.rest;

import com.avanza.tea.therapy.application.TrackingService;
import com.avanza.tea.therapy.application.TrackingService.ExecutionRequest;
import com.avanza.tea.therapy.application.TrackingService.TrackingView;
import com.avanza.tea.therapy.domain.model.aggregates.ActivityExecution;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/tracking")
public class TrackingController {
    private final TrackingService tracking;

    @GetMapping("/patients/{patient}")
    public TrackingView summary(@PathVariable Long patient,
                                @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
                                @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to) {
        return tracking.summary(patient, from, to);
    }

    @PutMapping("/routines/{routine}/activities/{detail}/executions/{date}")
    public ActivityExecution record(@PathVariable Long routine, @PathVariable Long detail,
                                    @PathVariable @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date,
                                    @RequestBody ExecutionRequest request) {
        return tracking.record(routine, detail, date, request);
    }
}
