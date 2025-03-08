package com.renacer.renacer.app.orders.models;

import java.util.UUID;

import com.fasterxml.jackson.annotation.JsonBackReference;
import com.renacer.renacer.app.products.models.ProductModel;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
@Entity
@Table(name = "order_items")
public class OrderItemsModel {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @NotNull(message = "quantity is required")
    private int quantity;

    @NotNull(message = "price is required")
    private float price;

    @NotBlank(message = "color is required")
    private String color;

    @NotBlank(message = "aroma is required")
    private String aroma;

    @ManyToOne
    @JoinColumn(name = "order_id", nullable = false)
    @JsonBackReference("order-items")
    private OrderModel order;

    @ManyToOne
    @JoinColumn(name = "product_id", nullable = false)
    @JsonBackReference("products")
    private ProductModel product;
}