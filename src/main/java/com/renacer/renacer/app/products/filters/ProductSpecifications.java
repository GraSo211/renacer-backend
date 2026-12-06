package com.renacer.renacer.app.products.filters;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Date;
import java.time.Instant;
import java.util.List;

import org.springframework.data.jpa.domain.Specification;

import com.renacer.renacer.app.fragrances.models.FragranceModel;
import com.renacer.renacer.app.products.models.ProductPromo;
import com.renacer.renacer.app.products.models.ProductModel;

import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.Expression;
import jakarta.persistence.criteria.Join;
import jakarta.persistence.criteria.Predicate;
import jakarta.persistence.criteria.Root;
import jakarta.persistence.criteria.Subquery;

public final class ProductSpecifications {

    private ProductSpecifications() {
    }

    public static Specification<ProductModel> from(ProductFilter filter) {
        return (root, query, cb) -> {
            // Un único "ahora" por consulta, para que todos los predicados de fecha coincidan.
            Instant now = Instant.now();
            List<Predicate> predicates = new ArrayList<>();

            if (notEmpty(filter.categories())) {
                predicates.add(root.get("category").in(filter.categories()));
            }
            if (filter.minPrice() != null) {
                predicates.add(cb.greaterThanOrEqualTo(finalPrice(root, cb, now), filter.minPrice()));
            }
            if (filter.maxPrice() != null) {
                predicates.add(cb.lessThanOrEqualTo(finalPrice(root, cb, now), filter.maxPrice()));
            }
            if (notEmpty(filter.fragranceIds())) {
                // Subconsulta en vez de JOIN: un producto con varios aromas no se repite
                // y el ORDER BY / count de la paginación siguen funcionando sin DISTINCT.
                Subquery<Integer> withFragrance = query.subquery(Integer.class);
                Root<ProductModel> sub = withFragrance.from(ProductModel.class);
                Join<ProductModel, FragranceModel> fragrance = sub.join("fragrances");
                withFragrance.select(cb.literal(1))
                        .where(cb.equal(sub.get("id"), root.get("id")),
                                fragrance.get("id").in(filter.fragranceIds()));
                predicates.add(cb.exists(withFragrance));
            }
            if (notEmpty(filter.promos())) {
                predicates.add(cb.or(filter.promos().stream()
                        .distinct()
                        .map(promo -> promoPredicate(promo, root, cb, now))
                        .toArray(Predicate[]::new)));
            }
            if (notEmpty(filter.availability()) && filter.availability().stream().distinct().count() == 1) {
                // Las dos opciones marcadas equivalen a no filtrar.
                predicates.add(availabilityPredicate(filter.availability().get(0), root, cb));
            }

            return cb.and(predicates.toArray(Predicate[]::new));
        };
    }

    /** Mismas reglas que ProductPromo, en SQL. */
    private static Predicate promoPredicate(Promo promo, Root<ProductModel> root, CriteriaBuilder cb, Instant now) {
        return switch (promo) {
            case NUEVO -> isNew(root, cb, now);
            case OFERTA -> onSale(root, cb, now);
        };
    }

    private static Predicate isNew(Root<ProductModel> root, CriteriaBuilder cb, Instant now) {
        Date defaultSince = Date.from(now.minus(ProductPromo.NEW_DURATION));
        return cb.or(
                cb.and(cb.isNotNull(root.get("newUntil")), cb.greaterThan(root.<Instant>get("newUntil"), now)),
                cb.and(cb.isNull(root.get("newUntil")), cb.greaterThan(root.<Date>get("created_at"), defaultSince)));
    }

    private static Predicate onSale(Root<ProductModel> root, CriteriaBuilder cb, Instant now) {
        return cb.and(
                cb.isNotNull(root.get("salePrice")),
                cb.lessThan(root.<Double>get("salePrice"), root.<Double>get("price")),
                cb.or(cb.isNull(root.get("saleStartsAt")),
                        cb.lessThanOrEqualTo(root.<Instant>get("saleStartsAt"), now)),
                cb.or(cb.isNull(root.get("saleEndsAt")), cb.greaterThan(root.<Instant>get("saleEndsAt"), now)));
    }

    private static Expression<Double> finalPrice(Root<ProductModel> root, CriteriaBuilder cb, Instant now) {
        return cb.<Double>selectCase()
                .when(onSale(root, cb, now), root.<Double>get("salePrice"))
                .otherwise(root.<Double>get("price"));
    }

    private static Predicate availabilityPredicate(Availability availability, Root<ProductModel> root,
            CriteriaBuilder cb) {
        // Igual que en la tienda: stock null significa "no se controla", o sea disponible.
        return switch (availability) {
            case IN_STOCK -> cb.or(cb.isNull(root.get("stock")), cb.greaterThan(root.<Integer>get("stock"), 0));
            case OUT_OF_STOCK -> cb.lessThanOrEqualTo(root.<Integer>get("stock"), 0);
        };
    }

    private static boolean notEmpty(Collection<?> values) {
        return values != null && !values.isEmpty();
    }
}
