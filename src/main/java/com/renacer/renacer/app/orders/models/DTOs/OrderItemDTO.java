package com.renacer.renacer.app.orders.models.DTOs;

import java.util.UUID;

import lombok.Data;

@Data
public class OrderItemDTO {

    private int quantity;

    private float price;

    private String color;

    private String aroma;

    private UUID product;

}
