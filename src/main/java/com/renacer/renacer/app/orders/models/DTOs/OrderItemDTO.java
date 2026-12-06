package com.renacer.renacer.app.orders.models.DTOs;

import java.util.UUID;

import lombok.Data;

/**
 * Lo que pide el cliente: producto y cantidad. El precio lo calcula el backend; expectedPrice
 * (opcional) es el precio unitario que vio el cliente y solo sirve para rechazar el pedido si cambió.
 */
@Data
public class OrderItemDTO {

    private int quantity;

    private Double expectedPrice;

    private String color;

    private String aroma;

    private UUID product;

}
