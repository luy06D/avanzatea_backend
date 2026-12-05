package com.avanza.tea.therapy.domain.model.aggregates;

import com.avanza.tea.therapy.domain.model.enums.CategoryPictograma;
import com.avanza.tea.therapy.domain.model.valueobjects.NamePictograma;
import com.avanza.tea.therapy.domain.model.valueobjects.UrlImage;

public class Pictograma {
    private Long idPictograma;
    private NamePictograma name;
    private CategoryPictograma category;
    private UrlImage imgUrl;

    // El constructor asegura que el objeto nace con todos sus datos válidos
    public Pictograma(Long idPictograma, NamePictograma name, CategoryPictograma category, UrlImage imgUrl) {
        if (category == null) {
            throw new IllegalArgumentException("La categoría es obligatoria");
        }
        
        this.idPictograma = idPictograma;
        this.name = name;
        this.category = category;
        this.imgUrl = imgUrl;
    }

    // Getters
    public Long getIdPictograma() { return idPictograma; }
    public NamePictograma getNombre() { return name; }
    public CategoryPictograma getCategoria() { return category; }
    public UrlImage getImgUrl() { return imgUrl; }

    // Métodos de comportamiento del dominio para modificar el objeto
    public void actualizarDetalles(NamePictograma nuevoNombre, CategoryPictograma nuevaCategoria, UrlImage nuevaUrl) {
        if (nuevaCategoria == null) {
            throw new IllegalArgumentException("La categoría no puede ser nula al actualizar");
        }
        this.name = nuevoNombre;
        this.category = nuevaCategoria;
        this.imgUrl = nuevaUrl;
    }
}