package com.avanza.tea.therapy.domain.repositories;

import com.avanza.tea.therapy.domain.model.aggregates.ActivityDetail;
import com.avanza.tea.therapy.domain.model.valueobjects.ActivityOrder;

import java.util.List;
import java.util.Optional;

// Repository : define las operaciones de guardado y busqueda.
public interface ActivityDetailRepository {
    ActivityDetail saveActivityDetail(ActivityDetail activityDetail); // save & update
    Optional<ActivityDetail> findById(Long id);
    List<ActivityDetail> findByRoutineId(Long idRoutine); // ordenado por order ascendente
    boolean existsActiveByRoutineIdAndOrder(Long idRoutine, ActivityOrder order);
}
