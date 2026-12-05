package com.avanza.tea.therapy.domain.repositories;

import com.avanza.tea.therapy.domain.model.aggregates.Activity;
import com.avanza.tea.therapy.domain.model.enums.CategoryActivity;

import java.util.List;
import java.util.Optional;

public interface ActivityRepository {

    Activity guardar(Activity actividad);

    Optional<Activity> buscarPorId(Long idActividades);

    List<Activity> listarTodas();

    List<Activity> buscarPorCategoria(CategoryActivity categoria);

    List<Activity> buscarPorPictograma(Long idPictograma);

    void eliminarPorId(Long idActividades);
}