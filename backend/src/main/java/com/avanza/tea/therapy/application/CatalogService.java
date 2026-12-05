package com.avanza.tea.therapy.application;

import com.avanza.tea.therapy.domain.model.aggregates.Activity;
import com.avanza.tea.therapy.domain.model.aggregates.Pictograma;
import com.avanza.tea.therapy.domain.model.enums.*;
import com.avanza.tea.therapy.domain.model.valueobjects.*;
import com.avanza.tea.therapy.domain.repositories.ActivityRepository;
import com.avanza.tea.therapy.domain.repositories.PictogramaRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Locale;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class CatalogService {
    private final PictogramaRepository pictograms;
    private final ActivityRepository activities;

    public List<PictogramView> pictograms(CategoryPictograma category, String search) {
        return (category == null ? pictograms.listarTodos() : pictograms.buscarPorCategoria(category))
                .stream().filter(item -> matchesSearch(item.getNombre().value(), search)).map(PictogramView::from).toList();
    }

    public PictogramView pictogram(Long id) {
        return PictogramView.from(requirePictogram(id));
    }

    @Transactional
    public PictogramView savePictogram(Long id, PictogramRequest request) {
        var name = new NamePictograma(request.name());
        var url = new UrlImage(request.imgUrl());
        if (url.value().length() > 255) throw new IllegalArgumentException("La URL admite hasta 255 caracteres.");
        var pictogram = id == null ? new Pictograma(null, name, request.category(), url) : requirePictogram(id);
        if (id != null) pictogram.actualizarDetalles(name, request.category(), url);
        return PictogramView.from(pictograms.guardar(pictogram));
    }

    @Transactional
    public void deletePictogram(Long id) {
        requirePictogram(id);
        if (!activities.buscarPorPictograma(id).isEmpty()) {
            throw new IllegalStateException("El pictograma está asociado a una actividad.");
        }
        pictograms.eliminarPorId(id);
    }

    public List<ActivityView> activities(CategoryActivity category, StatusActivity status, Long idPictograma, String search) {
        return (category == null ? activities.listarTodas() : activities.buscarPorCategoria(category))
                .stream().filter(item -> status == null || item.getStatus() == status)
                .filter(item -> idPictograma == null || idPictograma.equals(item.getIdPictograma()))
                .filter(item -> matchesSearch(item.getName().value(), search)).map(ActivityView::from).toList();
    }

    public ActivityView activity(Long id) {
        return ActivityView.from(requireActivity(id));
    }

    @Transactional
    public ActivityView saveActivity(Long id, ActivityRequest request) {
        requirePictogram(request.idPictograma());
        var status = id == null ? StatusActivity.ACTIVO : requireActivity(id).getStatus();
        if (request.horarioSugerido() != null && request.horarioSugerido().length() > 255
                || request.descripcion() != null && request.descripcion().length() > 255) {
            throw new IllegalArgumentException("El horario y la descripción admiten hasta 255 caracteres.");
        }
        if (request.duration() != null && request.duration().length() > 255) {
            throw new IllegalArgumentException("La duración admite hasta 255 caracteres.");
        }
        var activity = new Activity(id, request.idPictograma(), new NameActivity(request.name()),
                new DurationActivity(request.duration()), request.category(), request.horarioSugerido(),
                request.descripcion(), status);
        return ActivityView.from(activities.guardar(activity));
    }

    @Transactional
    public ActivityView changeActivityStatus(Long id, StatusActivity status) {
        var activity = requireActivity(id);
        if (status == null) throw new IllegalArgumentException("El estado es obligatorio.");
        if (status == StatusActivity.ACTIVO) activity.activar();
        else activity.desactivar();
        return ActivityView.from(activities.guardar(activity));
    }

    Activity requireActivity(Long id) {
        if (id == null) throw new IllegalArgumentException("La actividad es obligatoria.");
        return activities.buscarPorId(id).orElseThrow(() -> missing("Actividad"));
    }

    private Pictograma requirePictogram(Long id) {
        if (id == null) throw new IllegalArgumentException("El pictograma es obligatorio.");
        return pictograms.buscarPorId(id).orElseThrow(() -> missing("Pictograma"));
    }

    static boolean matchesSearch(String value, String search) {
        return search == null || value.toLowerCase(Locale.ROOT).contains(search.strip().toLowerCase(Locale.ROOT));
    }

    static ResponseStatusException missing(String resource) {
        return new ResponseStatusException(HttpStatus.NOT_FOUND, resource + " no encontrado.");
    }

    public record PictogramRequest(String name, CategoryPictograma category, String imgUrl) {}
    public record PictogramView(Long idPictograma, String name, CategoryPictograma category, String imgUrl) {
        static PictogramView from(Pictograma item) {
            return new PictogramView(item.getIdPictograma(), item.getNombre().value(),
                    item.getCategoria(), item.getImgUrl().value());
        }
    }

    public record ActivityRequest(Long idPictograma, String name, String duration, CategoryActivity category,
                                  String horarioSugerido, String descripcion) {}
    public record ActivityView(Long idActividades, Long idPictograma, String name, String duration,
                               CategoryActivity category, String horarioSugerido, String descripcion, StatusActivity status) {
        static ActivityView from(Activity item) {
            return new ActivityView(item.getIdActividades(), item.getIdPictograma(), item.getName().value(),
                    item.getDuration().value(), item.getCategory(), item.getHorarioSugerido(),
                    item.getDescripcion(), item.getStatus());
        }
    }
}
