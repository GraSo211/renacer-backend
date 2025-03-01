package com.renacer.renacer.app.fragrances.repository;

import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

import com.renacer.renacer.app.fragrances.models.FragranceModel;

@Repository
public interface FragranceRepository extends CrudRepository<FragranceModel, Integer>{

}