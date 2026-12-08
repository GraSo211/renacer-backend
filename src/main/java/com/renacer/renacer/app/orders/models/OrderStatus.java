package com.renacer.renacer.app.orders.models;

/** Etapa de preparación y entrega del pedido. Es independiente de si está pagado o aprobado. */
public enum OrderStatus {
    RECEIVED, PREPARING, SHIPPED, DELIVERED
}
