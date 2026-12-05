package com.avanza.tea.therapy.infraestructure.persistence.jpa.mapper;

import com.avanza.tea.therapy.domain.model.aggregates.Pictograma;
import com.avanza.tea.therapy.domain.model.enums.CategoryPictograma;
import com.avanza.tea.therapy.domain.model.valueobjects.NamePictograma;
import com.avanza.tea.therapy.domain.model.valueobjects.UrlImage;
import com.avanza.tea.therapy.infraestructure.persistence.jpa.entities.PictogramaEntity;
import org.springframework.stereotype.Component;

@Component
public class PictogramaMapper {

    // De Entidad de BD -> Objeto de Dominio
    public Pictograma toDomain(PictogramaEntity entity) {
        if (entity == null) return null;

        return new Pictograma(
            entity.getIdPictograma(),
            new NamePictograma(entity.getName()),
            CategoryPictograma.valueOf(entity.getCategory()),
            new UrlImage(entity.getImgUrl())
        );
    }

    // De Objeto de Dominio -> Entidad de BD
    public PictogramaEntity toEntity(Pictograma domain) {
        if (domain == null) return null;

        return new PictogramaEntity(
            domain.getIdPictograma(),
            domain.getNombre().value(),        // Extrae el String del Value Object
            domain.getCategoria().name(),       // Convierte el Enum a String
            domain.getImgUrl().value()          // Extrae el String del Value Object
        );
    }
}