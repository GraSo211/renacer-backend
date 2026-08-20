package com.renacer.renacer.app.products.repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.renacer.renacer.app.products.models.Category;
import com.renacer.renacer.app.products.models.ProductModel;

@Repository
public interface ProductRepository extends CrudRepository<ProductModel, UUID> {

    public Optional<ProductModel> findByName(String name);

    @Query("SELECT p FROM ProductModel p")
    Page<ProductModel> findAllProductsPaginated(Pageable pageable);

    public Optional<ProductModel> findBySlug(String slug);

    public List<ProductModel> findByIdIn(List<UUID> ids);

    Page<ProductModel> findByCategory(Category categoria, Pageable pageable);

    Page<ProductModel> findByNameContainingIgnoreCaseOrDescriptionContainingIgnoreCase(String name, String description,
            Pageable pageable);

    Page<ProductModel> findByFeaturedTrue(Pageable pageable);

    @Query("SELECT DISTINCT p FROM ProductModel p LEFT JOIN p.fragrances f WHERE (:category IS NULL OR p.category = :category) AND (:minPrice IS NULL OR p.price >= :minPrice) AND (:maxPrice IS NULL OR p.price <= :maxPrice) AND (:fragranceId IS NULL OR f.id = :fragranceId)")
    Page<ProductModel> filterProducts(@Param("category") Category category, @Param("minPrice") Double minPrice,
            @Param("maxPrice") Double maxPrice, @Param("fragranceId") Integer fragranceId, Pageable pageable);

}
