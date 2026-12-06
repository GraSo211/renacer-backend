package com.renacer.renacer.app.products.models;

import static java.time.temporal.ChronoUnit.DAYS;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.Instant;

import org.junit.jupiter.api.Test;

class ProductPromoTest {

    private static final Instant NOW = Instant.parse("2026-12-10T12:00:00Z");

    @Test
    void sinPrecioDeOfertaNoHayOferta() {
        assertEquals(SaleStatus.NONE, ProductPromo.saleStatus(100.0, null, null, null, NOW));
        assertEquals(100.0, ProductPromo.finalPrice(100.0, null, null, null, NOW));
    }

    @Test
    void precioDeOfertaMayorOIgualNoEsOferta() {
        assertEquals(SaleStatus.NONE, ProductPromo.saleStatus(100.0, 100.0, null, null, NOW));
        assertEquals(SaleStatus.NONE, ProductPromo.saleStatus(100.0, 120.0, null, null, NOW));
        assertEquals(100.0, ProductPromo.finalPrice(100.0, 120.0, null, null, NOW));
    }

    @Test
    void ofertaSinFechasEstaActiva() {
        assertEquals(SaleStatus.ACTIVE, ProductPromo.saleStatus(100.0, 80.0, null, null, NOW));
        assertTrue(ProductPromo.onSale(100.0, 80.0, null, null, NOW));
        assertEquals(80.0, ProductPromo.finalPrice(100.0, 80.0, null, null, NOW));
    }

    @Test
    void ofertaProgramada() {
        Instant startsAt = NOW.plusSeconds(1);
        assertEquals(SaleStatus.SCHEDULED, ProductPromo.saleStatus(100.0, 80.0, startsAt, null, NOW));
        assertFalse(ProductPromo.onSale(100.0, 80.0, startsAt, null, NOW));
        assertEquals(100.0, ProductPromo.finalPrice(100.0, 80.0, startsAt, null, NOW));
    }

    @Test
    void ofertaEmpiezaJustoAhora() {
        assertEquals(SaleStatus.ACTIVE, ProductPromo.saleStatus(100.0, 80.0, NOW, null, NOW));
    }

    @Test
    void ofertaVenceJustoAhora() {
        assertEquals(SaleStatus.EXPIRED, ProductPromo.saleStatus(100.0, 80.0, null, NOW, NOW));
        assertEquals(100.0, ProductPromo.finalPrice(100.0, 80.0, null, NOW, NOW));
    }

    @Test
    void nuevoPorDefecto30Dias() {
        assertTrue(ProductPromo.isNew(NOW.minus(29, DAYS), null, NOW));
        assertFalse(ProductPromo.isNew(NOW.minus(30, DAYS), null, NOW));
    }

    @Test
    void newUntilManda() {
        assertTrue(ProductPromo.isNew(NOW.minus(365, DAYS), NOW.plusSeconds(1), NOW));
        assertFalse(ProductPromo.isNew(NOW, NOW, NOW));
    }
}
