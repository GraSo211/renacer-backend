package com.renacer.renacer.app.products.models;

import java.time.Duration;
import java.time.Instant;

/**
 * Reglas de "nuevo" y "en oferta". Única fuente de verdad: la entidad las expone en el JSON
 * y ProductSpecifications las replica en SQL para los filtros.
 */
public final class ProductPromo {

    /** Cuánto tiempo se muestra un producto como nuevo si no se indica otra fecha. */
    public static final Duration NEW_DURATION = Duration.ofDays(30);

    private ProductPromo() {
    }

    public static SaleStatus saleStatus(Double price, Double salePrice, Instant startsAt, Instant endsAt,
            Instant now) {
        if (salePrice == null || price == null || salePrice >= price) {
            return SaleStatus.NONE;
        }
        if (startsAt != null && now.isBefore(startsAt)) {
            return SaleStatus.SCHEDULED;
        }
        if (endsAt != null && !now.isBefore(endsAt)) {
            return SaleStatus.EXPIRED;
        }
        return SaleStatus.ACTIVE;
    }

    public static boolean onSale(Double price, Double salePrice, Instant startsAt, Instant endsAt, Instant now) {
        return saleStatus(price, salePrice, startsAt, endsAt, now) == SaleStatus.ACTIVE;
    }

    public static double finalPrice(Double price, Double salePrice, Instant startsAt, Instant endsAt,
            Instant now) {
        return onSale(price, salePrice, startsAt, endsAt, now) ? salePrice : price;
    }

    /** Sin newUntil vale la regla por defecto (alta + 30 días); sin ninguna fecha, es un producto recién creado. */
    public static boolean isNew(Instant createdAt, Instant newUntil, Instant now) {
        Instant until = newUntil != null ? newUntil : createdAt != null ? createdAt.plus(NEW_DURATION) : null;
        return until == null || now.isBefore(until);
    }
}
