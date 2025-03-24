package com.renacer.renacer.app.products.repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;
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

}
