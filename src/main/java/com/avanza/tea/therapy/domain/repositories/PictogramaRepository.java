package com.avanza.tea.therapy.domain.repositories;

import com.avanza.tea.therapy.domain.model.aggregates.Pictograma;
import com.avanza.tea.therapy.domain.model.enums.CategoryPictograma;

import java.util.List;
import java.util.Optional;

public interface PictogramaRepository {

    // Guardar o actualizar un pictograma en el sistema
    Pictograma guardar(Pictograma pictograma);

    // Buscar un pictograma por su identificador único
    Optional<Pictograma> buscarPorId(Long idPictograma);

    // Obtener el listado completo de pictogramas
    List<Pictograma> listarTodos();

    // Buscar pictogramas filtrando por su categoría de dominio
    List<Pictograma> buscarPorCategoria(CategoryPictograma categoria);

    // Eliminar un pictograma por su ID
    void eliminarPorId(Long idPictograma);
}