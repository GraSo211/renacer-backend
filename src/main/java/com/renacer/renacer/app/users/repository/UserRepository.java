package com.renacer.renacer.app.users.repository;

import java.util.Optional;
import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

import com.renacer.renacer.app.users.models.UserModel;

@Repository
public interface UserRepository extends CrudRepository<UserModel, UUID> {

    @Query("SELECT u FROM UserModel u")
    Page<UserModel> findAllUsersPaginated(Pageable pageable);

    public Optional<UserModel> findByUsername(String username);

    public Optional<UserModel> findByEmail(String email);
}
