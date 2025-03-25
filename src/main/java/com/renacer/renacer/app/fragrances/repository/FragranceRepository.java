package com.renacer.renacer.app.fragrances.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

import com.renacer.renacer.app.fragrances.models.FragranceModel;

@Repository
public interface FragranceRepository extends CrudRepository<FragranceModel, Integer> {
    @Query("SELECT f FROM FragranceModel f")
    Page<FragranceModel> findAllFragrancesPaginated(Pageable pageable);
}