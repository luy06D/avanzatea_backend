package com.avanza.tea.therapy.infraestructure.persistence.jpa.adapters;

import com.avanza.tea.therapy.domain.model.aggregates.Pictograma;
import com.avanza.tea.therapy.domain.model.enums.CategoryPictograma;
import com.avanza.tea.therapy.domain.repositories.PictogramaRepository; // Interfaz de tu Dominio
import com.avanza.tea.therapy.infraestructure.persistence.jpa.entities.PictogramaEntity;
import com.avanza.tea.therapy.infraestructure.persistence.jpa.mapper.PictogramaMapper;
import com.avanza.tea.therapy.infraestructure.persistence.jpa.repositories.PictogramaJpaRepository;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Component
public class PictogramaRepositoryAdapter implements PictogramaRepository {

    private final PictogramaJpaRepository pictogramaJpaRepository;
    private final PictogramaMapper mapper;

    public PictogramaRepositoryAdapter(PictogramaJpaRepository pictogramaJpaRepository, PictogramaMapper mapper) {
        this.pictogramaJpaRepository = pictogramaJpaRepository;
        this.mapper = mapper;
    }

    @Override
    public Pictograma guardar(Pictograma pictograma) {
        PictogramaEntity entity = mapper.toEntity(pictograma);
        PictogramaEntity guardado = pictogramaJpaRepository.save(entity);
        return mapper.toDomain(guardado);
    }

    @Override
    public Optional<Pictograma> buscarPorId(Long id) {
        return pictogramaJpaRepository.findById(id)
                .map(mapper::toDomain);
    }

    @Override
    public List<Pictograma> listarTodos() {
        return pictogramaJpaRepository.findAll().stream()
                .map(mapper::toDomain)
                .collect(Collectors.toList());
    }

    @Override
    public List<Pictograma> buscarPorCategoria(CategoryPictograma categoria) {
        return pictogramaJpaRepository.findAll().stream()
                .map(mapper::toDomain)
                .filter(p -> p.getCategoria() == categoria)
                .collect(Collectors.toList());
    }

    @Override
    public void eliminarPorId(Long idPictograma) {
        pictogramaJpaRepository.deleteById(idPictograma);
    }
}
