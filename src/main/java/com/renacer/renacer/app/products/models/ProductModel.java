package com.renacer.renacer.app.products.models;

import java.util.Date;
import java.util.List;
import java.util.UUID;

import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonManagedReference;
import com.renacer.renacer.app.orders.models.OrderItemsModel;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Entity
@Table(name = "products")
@NoArgsConstructor
public class ProductModel {

    @GeneratedValue(strategy = GenerationType.UUID)
    private @Id UUID id;

    @NotNull(message = "name is required")
    @NotBlank(message = "name is required")
    @Size(min = 2, max = 100, message = "name must be between 2 and 100 characters")
    private String name;

    @NotNull(message = "description is required")
    @NotBlank(message = "description is required")
    private String description;

    @NotNull(message = "category is required")
    @Enumerated(EnumType.STRING)
    private Category category;

    private List<String> images;

    @NotNull(message = "price is required")
    @Positive(message = "price must be greater than zero")
    private Double price;

    private String slug;

    @CreationTimestamp
    private Date created_at;
    @UpdateTimestamp
    private Date updated_at;

    @OneToMany(mappedBy = "product", cascade = CascadeType.ALL)
    @JsonManagedReference("products")
    private List<OrderItemsModel> orderItemModel;

    @JsonCreator(mode = JsonCreator.Mode.DELEGATING)
    public ProductModel(String id) {
        this.id = UUID.fromString(id);
    }
}
