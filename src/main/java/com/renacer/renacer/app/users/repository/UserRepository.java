package com.renacer.renacer.app.users.repository;

import java.util.Optional;
import java.util.UUID;

import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

import com.renacer.renacer.app.users.models.UserModel;

@Repository
public interface UserRepository extends CrudRepository<UserModel, UUID> {
    public Optional<UserModel> findByUsername(String username);

    public Optional<UserModel> findByEmail(String email);
}
