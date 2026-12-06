package com.renacer.renacer.app.reviews.models;

/**
 * Lo que necesita el formulario de la ficha: si el usuario compró el producto
 * (y por lo tanto puede reseñarlo) y su reseña actual, si ya dejó una.
 */
public record MyReviewDTO(boolean canReview, ReviewModel review) {
}
