package com.renacer.renacer.app.products.models;

import java.time.Instant;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.persistence.Transient;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.UUID;

import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import com.renacer.renacer.app.fragrances.models.FragranceModel;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.JoinTable;
import jakarta.persistence.ManyToMany;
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
    // En la base es TEXT: sin esto Hibernate intenta pasarla a varchar(255) en cada arranque y falla.
    @Column(columnDefinition = "TEXT")
    private String description;

    @NotNull(message = "category is required")
    @Enumerated(EnumType.STRING)
    private Category category;

    private List<String> images;

    @NotNull(message = "price is required")
    @Positive(message = "price must be greater than zero")
    private Double price;

    private Integer stock;

    private Boolean featured = false;

    private Double salePrice;

    /** Inicio de la oferta. Nulo: la oferta rige desde ya. */
    private Instant saleStartsAt;

    /** Fin de la oferta (exclusivo). Nulo: la oferta no vence. */
    private Instant saleEndsAt;

    /** Hasta cuándo se muestra como nuevo. Nulo: alta + 30 días. */
    private Instant newUntil;

    @ManyToMany
    @JoinTable(name = "product_fragrances", joinColumns = @JoinColumn(name = "product_id"), inverseJoinColumns = @JoinColumn(name = "fragrance_id"))
    private List<FragranceModel> fragrances = new ArrayList<>();

    private String slug;

    /** Promedio de reseñas (1–5, un decimal). Nulo: sin reseñas. Lo mantiene ReviewService. */
    private Double rating;

    /** Cantidad de reseñas. Lo mantiene ReviewService. */
    private Integer reviewCount = 0;

    public Integer getReviewCount() {
        return reviewCount == null ? 0 : reviewCount;
    }

    @CreationTimestamp
    private Date created_at;
    @UpdateTimestamp
    private Date updated_at;

    // Estado calculado en cada lectura: no se guarda, así vence solo.

    @Transient
    @JsonProperty("isNew")
    public boolean getIsNew() {
        return ProductPromo.isNew(created_at != null ? created_at.toInstant() : null, newUntil, Instant.now());
    }

    @Transient
    @JsonProperty("onSale")
    public boolean getOnSale() {
        return ProductPromo.onSale(price, salePrice, saleStartsAt, saleEndsAt, Instant.now());
    }

    @Transient
    @JsonProperty("finalPrice")
    public Double getFinalPrice() {
        return price == null ? null : ProductPromo.finalPrice(price, salePrice, saleStartsAt, saleEndsAt, Instant.now());
    }

    @Transient
    @JsonProperty("saleStatus")
    public SaleStatus getSaleStatus() {
        return ProductPromo.saleStatus(price, salePrice, saleStartsAt, saleEndsAt, Instant.now());
    }

}
