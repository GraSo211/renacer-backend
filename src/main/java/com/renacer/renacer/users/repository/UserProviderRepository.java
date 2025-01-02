package com.renacer.renacer.users.repository;


import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

import com.renacer.renacer.users.models.UserProviderModel;

@Repository
public interface  UserProviderRepository extends CrudRepository<UserProviderModel, Integer>  {

}
