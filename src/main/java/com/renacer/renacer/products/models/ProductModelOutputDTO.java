package com.renacer.renacer.products.models;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class ProductModelOutputDTO {
    @NotNull(message = "name is required")
    @NotBlank(message = "name is required")
    @Size(min = 2, max = 100, message = "name must be between 2 and 100 characters")
    String name;

    @NotNull(message = "description is required")
    @NotBlank(message = "description is required")
    String description;

    @NotNull(message = "category is required")
    @NotBlank(message = "category is required")
    @Size(min = 2, max = 50, message = "category must be between 2 and 100 characters")
    Category category;

    @NotNull(message = "image is required")
    @NotBlank(message = "image is required")
    @Size(min = 2, max = 500, message = "image must be between 2 and 500 characters")
    String image;

    @NotNull(message = "price is required")
    Double price;
}
