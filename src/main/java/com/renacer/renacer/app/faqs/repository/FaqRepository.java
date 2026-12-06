package com.renacer.renacer.app.faqs.repository;

import java.util.List;

import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

import com.renacer.renacer.app.faqs.models.FaqModel;

@Repository
public interface FaqRepository extends CrudRepository<FaqModel, Integer> {

    List<FaqModel> findAllByOrderByPositionAscIdAsc();

    @Query("SELECT COALESCE(MAX(f.position), -1) FROM FaqModel f")
    int findMaxPosition();
}
