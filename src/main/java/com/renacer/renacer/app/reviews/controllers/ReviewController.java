package com.renacer.renacer.app.reviews.controllers;

import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.renacer.renacer.app.reviews.models.AdminReviewDTO;
import com.renacer.renacer.app.reviews.models.MyReviewDTO;
import com.renacer.renacer.app.reviews.models.ReviewInputDTO;
import com.renacer.renacer.app.reviews.models.ReviewModel;
import com.renacer.renacer.app.reviews.services.ReviewService;
import com.renacer.renacer.configuration.security.CurrentUser;

import jakarta.validation.Valid;
import lombok.AllArgsConstructor;

@RestController
@RequestMapping("/api/reviews")
@AllArgsConstructor
public class ReviewController {

    private final ReviewService reviewService;
    private final CurrentUser currentUser;

    /** Público: las reseñas de un producto, las más nuevas primero. */
    @GetMapping("/product/{productId}")
    public ResponseEntity<Page<ReviewModel>> getProductReviews(@PathVariable UUID productId,
            @PageableDefault(size = 10, sort = "createdAt", direction = Sort.Direction.DESC) Pageable pageable) {
        return ResponseEntity.ok(reviewService.findByProduct(productId, pageable));
    }

    /** Solo administrador: todas las reseñas, para moderarlas. */
    @GetMapping("/admin")
    public ResponseEntity<Page<AdminReviewDTO>> getAdminReviews(
            @RequestParam(defaultValue = "0") int rating,
            @RequestParam(required = false) String q,
            @PageableDefault(size = 10, sort = "createdAt", direction = Sort.Direction.DESC) Pageable pageable) {
        return ResponseEntity.ok(reviewService.searchForAdmin(rating, q, pageable));
    }

    /** Si el usuario de la petición puede reseñar el producto y su reseña actual. */
    @GetMapping("/product/{productId}/me")
    public ResponseEntity<MyReviewDTO> getMyReview(@PathVariable UUID productId) {
        return ResponseEntity.ok(reviewService.findMine(productId, currentUser.get()));
    }

    /** Crea o actualiza la reseña del usuario de la petición. */
    @PostMapping("/product/{productId}")
    public ResponseEntity<ReviewModel> postReview(@PathVariable UUID productId,
            @Valid @RequestBody ReviewInputDTO input) {
        return new ResponseEntity<>(reviewService.saveReview(productId, input, currentUser.get()), HttpStatus.OK);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteReview(@PathVariable UUID id) {
        reviewService.deleteReview(id, currentUser.get(), currentUser.isAdmin());
        return ResponseEntity.noContent().build();
    }
}
