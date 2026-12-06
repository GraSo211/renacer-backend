package com.renacer.renacer.app.products.filters;

import java.util.List;

import com.renacer.renacer.app.products.models.Category;

/**
 * Filtros del catálogo. Dentro de un mismo filtro los valores se combinan con OR
 * (ENVASE o MOLDE); entre filtros distintos, con AND. Una lista vacía o null no filtra.
 */
public record ProductFilter(
        List<Category> categories,
        Double minPrice,
        Double maxPrice,
        List<Integer> fragranceIds,
        List<Promo> promos,
        List<Availability> availability) {

    public static ProductFilter empty() {
        return new ProductFilter(null, null, null, null, null, null);
    }
}
