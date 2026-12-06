package com.renacer.renacer.app.products.models;

/** Estado de la oferta de un producto en un momento dado. */
public enum SaleStatus {
    /** Sin precio de oferta válido (nulo o no menor al precio). */
    NONE,
    /** Tiene oferta pero todavía no empezó. */
    SCHEDULED,
    /** La oferta está vigente: se cobra el precio de oferta. */
    ACTIVE,
    /** La oferta ya terminó. */
    EXPIRED
}
