package com.renacer.renacer.app.orders.models;

import java.util.UUID;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
@Entity
@Table(name = "order_items")
public class OrderItemModel {
    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    private UUID id;

    @NotBlank(message = "quantity is required")
    private int quantity;

    @NotBlank(message = "price is required")
    private float price;

    @NotBlank(message = "color is required")
    private String color;

    @NotBlank(message = "aroma is required")
    private String aroma;

    @ManyToOne()
    @JoinColumn(name = "order_id")
    private OrderModel order;

}