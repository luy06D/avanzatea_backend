package com.avanza.tea.therapy.infraestructure.persistence.jpa.adapters;

import com.avanza.tea.therapy.domain.model.aggregates.ActivityDetail;
import com.avanza.tea.therapy.domain.model.enums.StateActivityDetail;
import com.avanza.tea.therapy.domain.model.valueobjects.ActivityOrder;
import com.avanza.tea.therapy.domain.repositories.ActivityDetailRepository;
import com.avanza.tea.therapy.infraestructure.persistence.jpa.entities.ActivityDetailEntity;
import com.avanza.tea.therapy.infraestructure.persistence.jpa.mapper.ActivityDetailMapper;
import com.avanza.tea.therapy.infraestructure.persistence.jpa.repositories.ActivityDetailJpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public class ActivityDetailRepositoryAdapter implements ActivityDetailRepository {

    private final ActivityDetailJpaRepository jpaRepository;
    private final ActivityDetailMapper mapper;

    public ActivityDetailRepositoryAdapter(ActivityDetailJpaRepository jpaRepository, ActivityDetailMapper mapper) {
        this.jpaRepository = jpaRepository;
        this.mapper = mapper;
    }

    // Save maneja creación y actualización
    @Override
    public ActivityDetail saveActivityDetail(ActivityDetail activityDetail) {
        ActivityDetailEntity saved = jpaRepository.save(mapper.toEntity(activityDetail));
        return mapper.toDomain(saved);
    }

    @Override
    public Optional<ActivityDetail> findById(Long id) {
        return jpaRepository.findById(id).map(mapper::toDomain);
    }

    @Override
    public List<ActivityDetail> findByRoutineId(Long idRoutine) {
        return jpaRepository.findByIdRoutineOrderByActivityOrderAsc(idRoutine).stream()
                .map(mapper::toDomain).toList();
    }

    @Override
    public boolean existsActiveByRoutineIdAndOrder(Long idRoutine, ActivityOrder order) {
        return jpaRepository.existsByIdRoutineAndActivityOrderAndStatus(
                idRoutine, order.value(), StateActivityDetail.ACTIVE.name());
    }
}
