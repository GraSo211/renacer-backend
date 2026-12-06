package com.renacer.renacer.app.orders.models.DTOs;

import java.util.UUID;

import lombok.Data;

@Data
/** Lo que pide el cliente: producto y cantidad. El precio lo calcula el backend. */
public class OrderItemDTO {

    private int quantity;


    private String color;

    private String aroma;

    private UUID product;

}
