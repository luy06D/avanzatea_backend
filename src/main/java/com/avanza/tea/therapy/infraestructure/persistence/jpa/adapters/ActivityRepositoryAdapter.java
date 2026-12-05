package com.avanza.tea.therapy.infraestructure.persistence.jpa.adapters;

import com.avanza.tea.therapy.domain.model.aggregates.Activity;
import com.avanza.tea.therapy.domain.model.enums.CategoryActivity;
import com.avanza.tea.therapy.domain.repositories.ActivityRepository;
import com.avanza.tea.therapy.infraestructure.persistence.jpa.entities.ActivityEntity;
import com.avanza.tea.therapy.infraestructure.persistence.jpa.mapper.ActivityMapper;
import com.avanza.tea.therapy.infraestructure.persistence.jpa.repositories.ActivityJpaRepository;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Component
public class ActivityRepositoryAdapter implements ActivityRepository {

    private final ActivityJpaRepository activityJpaRepository;
    private final ActivityMapper mapper;

    public ActivityRepositoryAdapter(ActivityJpaRepository activityJpaRepository, ActivityMapper mapper) {
        this.activityJpaRepository = activityJpaRepository;
        this.mapper = mapper;
    }

    @Override
    public Activity guardar(Activity actividad) {
        ActivityEntity entity = mapper.toEntity(actividad);
        ActivityEntity guardada = activityJpaRepository.save(entity);
        return mapper.toDomain(guardada);
    }

    @Override
    public Optional<Activity> buscarPorId(Long idActividades) {
        return activityJpaRepository.findById(idActividades)
                .map(mapper::toDomain);
    }

    @Override
    public List<Activity> listarTodas() {
        return activityJpaRepository.findAll().stream()
                .map(mapper::toDomain)
                .collect(Collectors.toList());
    }

    @Override
    public List<Activity> buscarPorCategoria(CategoryActivity categoria) {
        return activityJpaRepository.findByCategoria(categoria.name()).stream()
                .map(mapper::toDomain)
                .collect(Collectors.toList());
    }

    @Override
    public List<Activity> buscarPorPictograma(Long idPictograma) {
        return activityJpaRepository.findByPictograma_IdPictograma(idPictograma).stream()
                .map(mapper::toDomain)
                .collect(Collectors.toList());
    }

    @Override
    public void eliminarPorId(Long idActividades) {
        activityJpaRepository.deleteById(idActividades);
    }
}