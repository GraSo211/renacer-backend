package com.renacer.renacer.app.reviews.repository;

import java.util.Optional;
import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.data.repository.query.Param;

import com.renacer.renacer.app.reviews.models.ReviewModel;

public interface ReviewRepository extends CrudRepository<ReviewModel, UUID> {

    Page<ReviewModel> findByProductId(UUID productId, Pageable pageable);

    // Consulta explícita: ReviewModel expone getUserId() para el JSON y eso confunde a la derivación por nombre.
    @Query("SELECT r FROM ReviewModel r WHERE r.product.id = :productId AND r.user.id = :userId")
    Optional<ReviewModel> findByProductIdAndUserId(@Param("productId") UUID productId, @Param("userId") UUID userId);

    @Query("SELECT AVG(r.rating) FROM ReviewModel r WHERE r.product.id = :productId")
    Double averageRating(@Param("productId") UUID productId);

    long countByProductId(UUID productId);

    @Modifying
    @Query("DELETE FROM ReviewModel r WHERE r.product.id = :productId")
    void deleteByProductId(@Param("productId") UUID productId);
}
