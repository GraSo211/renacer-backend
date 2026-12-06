package com.renacer.renacer.error.exceptions;

import java.util.Map;
import java.util.UUID;

/**
 * El precio que vio el cliente ya no es el vigente (p. ej. empezó o terminó una oferta).
 * Lleva los precios vigentes por id de producto para que el cliente actualice el carrito.
 */
public class PriceChangedException extends RuntimeException {

    private final Map<UUID, Double> prices;

    public PriceChangedException(String message, Map<UUID, Double> prices) {
        super(message);
        this.prices = Map.copyOf(prices);
    }

    public Map<UUID, Double> getPrices() {
        return prices;
    }
}
