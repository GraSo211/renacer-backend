package com.renacer.renacer.app.users.repository;

import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

import com.renacer.renacer.app.users.models.UserProviderModel;

@Repository
public interface UserProviderRepository extends CrudRepository<UserProviderModel, Integer> {

}
