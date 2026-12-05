package com.avanza.tea.therapy.interfaces.rest;

import com.avanza.tea.therapy.application.CatalogService;
import com.avanza.tea.therapy.application.CatalogService.ActivityRequest;
import com.avanza.tea.therapy.application.CatalogService.ActivityView;
import com.avanza.tea.therapy.domain.model.enums.CategoryActivity;
import com.avanza.tea.therapy.domain.model.enums.StatusActivity;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/activities")
public class ActivityController {
    private final CatalogService service;

    @GetMapping
    public List<ActivityView> list(@RequestParam(required = false) CategoryActivity category,
                                   @RequestParam(required = false) StatusActivity status,
                                   @RequestParam(required = false) Long idPictograma,
                                   @RequestParam(required = false) String search) {
        return service.activities(category, status, idPictograma, search);
    }

    @GetMapping("/{id}")
    public ActivityView find(@PathVariable Long id) {
        return service.activity(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ActivityView create(@RequestBody ActivityRequest request) {
        return service.saveActivity(null, request);
    }

    @PutMapping("/{id}")
    public ActivityView update(@PathVariable Long id, @RequestBody ActivityRequest request) {
        return service.saveActivity(id, request);
    }

    @PatchMapping("/{id}/status")
    public ActivityView changeStatus(@PathVariable Long id, @RequestBody StatusRequest request) {
        return service.changeActivityStatus(id, request.status());
    }

    public record StatusRequest(StatusActivity status) {}

}
