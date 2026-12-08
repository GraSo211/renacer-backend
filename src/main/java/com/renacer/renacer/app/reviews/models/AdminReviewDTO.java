package com.renacer.renacer.app.reviews.models;

import java.util.Date;
import java.util.UUID;

/** Reseña con los datos del producto, para el listado de moderación del administrador. */
public record AdminReviewDTO(UUID id, int rating, String comment, String authorName, UUID productId,
        String productName, String productSlug, Date createdAt) {

    public static AdminReviewDTO of(ReviewModel review) {
        return new AdminReviewDTO(review.getId(), review.getRating(), review.getComment(), review.getAuthorName(),
                review.getProduct().getId(), review.getProduct().getName(), review.getProduct().getSlug(),
                review.getCreatedAt());
    }
}
