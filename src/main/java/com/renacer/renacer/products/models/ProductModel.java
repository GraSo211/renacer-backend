package com.renacer.renacer.products.models;

import java.util.Date;
import java.util.UUID;

import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
@Entity
@Table(name = "products")
public class ProductModel {

    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private @Id UUID id;

    @NotNull(message = "name is required")
    @NotBlank(message = "name is required")
    @Size(min = 2, max = 100, message = "name must be between 2 and 100 characters")
    private String name;

    @NotNull(message = "description is required")
    @NotBlank(message = "description is required")
    private String description;

    @NotNull(message = "category is required")
    @NotBlank(message = "category is required")
    @Size(min = 2, max = 50, message = "category must be between 2 and 100 characters")
    @Enumerated(EnumType.STRING)
    private Category category;

    @NotNull(message = "image is required")
    @NotBlank(message = "image is required")
    @Size(min = 2, max = 500, message = "image must be between 2 and 500 characters")
    private String image;

    @NotNull(message = "price is required")
    @Positive(message = "price must be greater than zero")
    private Double price;

    @CreationTimestamp
    private Date created_at;
    @UpdateTimestamp
    private Date updated_at;
}
