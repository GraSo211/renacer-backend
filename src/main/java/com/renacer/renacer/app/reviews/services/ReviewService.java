package com.renacer.renacer.app.reviews.services;

import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.renacer.renacer.app.orders.repository.OrderRepository;
import com.renacer.renacer.app.products.models.ProductModel;
import com.renacer.renacer.app.products.repository.ProductRepository;
import com.renacer.renacer.app.reviews.models.AdminReviewDTO;
import com.renacer.renacer.app.reviews.models.MyReviewDTO;
import com.renacer.renacer.app.reviews.models.ReviewInputDTO;
import com.renacer.renacer.app.reviews.models.ReviewModel;
import com.renacer.renacer.app.reviews.repository.ReviewRepository;
import com.renacer.renacer.app.users.models.UserModel;
import com.renacer.renacer.error.exceptions.NotFoundException;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class ReviewService {

    private final ReviewRepository reviewRepository;
    private final ProductRepository productRepository;
    private final OrderRepository orderRepository;

    public Page<ReviewModel> findByProduct(UUID productId, Pageable pageable) {
        return reviewRepository.findByProductId(productId, pageable);
    }

    @Transactional(readOnly = true)
    public Page<AdminReviewDTO> searchForAdmin(int rating, String q, Pageable pageable) {
        int normalizedRating = rating >= 1 && rating <= 5 ? rating : 0;
        String normalizedQuery = q == null ? "" : q.trim().toLowerCase();
        return reviewRepository.searchReviews(normalizedRating, normalizedQuery, pageable).map(AdminReviewDTO::of);
    }

    public MyReviewDTO findMine(UUID productId, UserModel user) {
        boolean canReview = orderRepository.hasPurchased(user.getId(), productId);
        ReviewModel review = reviewRepository.findByProductIdAndUserId(productId, user.getId()).orElse(null);
        return new MyReviewDTO(canReview, review);
    }

    /**
     * Crea la reseña del usuario o, si ya tenía una, la reemplaza. Solo puede
     * reseñar quien compró el producto.
     */
    @Transactional
    public ReviewModel saveReview(UUID productId, ReviewInputDTO input, UserModel user) {
        ProductModel product = productRepository.findById(productId)
                .orElseThrow(() -> new NotFoundException("Product", productId.toString()));

        if (!orderRepository.hasPurchased(user.getId(), productId)) {
            throw new AccessDeniedException("Solo quienes compraron este producto pueden reseñarlo.");
        }

        ReviewModel review = reviewRepository.findByProductIdAndUserId(productId, user.getId())
                .orElseGet(ReviewModel::new);
        review.setProduct(product);
        review.setUser(user);
        review.setRating(input.getRating());
        review.setComment(cleanComment(input.getComment()));

        ReviewModel saved = reviewRepository.save(review);
        refreshProductRating(product);
        return saved;
    }

    /** Borra una reseña: su autor o un administrador. */
    @Transactional
    public void deleteReview(UUID reviewId, UserModel user, boolean isAdmin) {
        ReviewModel review = reviewRepository.findById(reviewId)
                .orElseThrow(() -> new NotFoundException("Review", reviewId.toString()));
        if (!isAdmin && !review.getUser().getId().equals(user.getId())) {
            throw new AccessDeniedException("No tiene permiso sobre esta reseña.");
        }
        ProductModel product = review.getProduct();
        reviewRepository.delete(review);
        refreshProductRating(product);
    }

    /**
     * Guarda el promedio y la cantidad en el producto, así los listados del
     * catálogo los muestran sin consultar las reseñas de cada tarjeta.
     */
    private void refreshProductRating(ProductModel product) {
        long count = reviewRepository.countByProductId(product.getId());
        Double average = reviewRepository.averageRating(product.getId());
        product.setReviewCount((int) count);
        product.setRating(count == 0 || average == null ? null : Math.round(average * 10) / 10.0);
        productRepository.save(product);
    }

    private static String cleanComment(String comment) {
        if (comment == null) {
            return null;
        }
        String trimmed = comment.trim();
        return trimmed.isEmpty() ? null : trimmed;
    }
}
