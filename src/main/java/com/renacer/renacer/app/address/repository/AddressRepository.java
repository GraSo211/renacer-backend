package com.renacer.renacer.app.address.repository;

import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import com.renacer.renacer.app.address.models.UserAddressModel;

@Repository
public interface AddressRepository extends CrudRepository<UserAddressModel, UUID> {
    Optional<UserAddressModel> findByUser_Id(UUID id);

    @Modifying
    @Transactional
    @Query("delete from UserAddressModel u where u.user.id = :id")
    int deleteByUser_Id(UUID id);
}
