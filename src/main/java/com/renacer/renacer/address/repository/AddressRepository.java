package com.renacer.renacer.address.repository;

import java.util.UUID;

import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

import com.renacer.renacer.address.models.UserAddressModel;

@Repository
public interface AddressRepository extends CrudRepository<UserAddressModel, UUID> {

}
