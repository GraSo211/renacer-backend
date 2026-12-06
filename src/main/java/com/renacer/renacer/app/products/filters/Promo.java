package com.renacer.renacer.app.products.filters;

public enum Promo {
    /** Productos dentro de su período de novedad (newUntil, o alta + 30 días). */
    NUEVO,
    /** Productos con una oferta vigente ahora (precio menor y dentro de sus fechas). */
    OFERTA
}
