package com.renacer.renacer.app.products.models;

import java.time.Instant;

import java.util.List;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class ProductModelInputDTO {
    @NotNull(message = "name is required")
    @NotBlank(message = "name is required")
    @Size(min = 2, max = 100, message = "name must be between 2 and 100 characters")
    String name;

    @NotNull(message = "description is required")
    @NotBlank(message = "description is required")
    String description;

    @NotNull(message = "category is required")
    Category category;

    @NotNull(message = "price is required")
    Double price;

    Integer stock;

    Boolean featured;

    Double salePrice;

    Instant saleStartsAt;

    Instant saleEndsAt;

    Instant newUntil;

    List<Integer> fragranceIds;
}
