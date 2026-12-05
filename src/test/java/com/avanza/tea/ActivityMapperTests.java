package com.avanza.tea;

import com.avanza.tea.therapy.infraestructure.persistence.jpa.entities.ActivityEntity;
import com.avanza.tea.therapy.infraestructure.persistence.jpa.mapper.ActivityMapper;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

class ActivityMapperTests {
    @Test
    void mapsExistingActivityWithoutPictogramInBothDirections() {
        var mapper = new ActivityMapper();
        var entity = new ActivityEntity(2L, null, "Saludar", "5 min",
                "SOCIALIZACION", null, null, "ACTIVO");

        var activity = mapper.toDomain(entity);

        assertEquals(entity.getIdActividades(), activity.getIdActividades());
        assertNull(activity.getIdPictograma());
        assertEquals(entity, mapper.toEntity(activity));
    }
}
