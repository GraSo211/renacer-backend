package com.renacer.renacer.app.users.repository;

import java.util.Optional;
import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.renacer.renacer.app.users.models.UserModel;

@Repository
public interface UserRepository extends CrudRepository<UserModel, UUID> {

    @Query("SELECT u FROM UserModel u")
    Page<UserModel> findAllUsersPaginated(Pageable pageable);

    /** role vacío = todos. q busca en usuario y email; vacío no filtra. */
    @Query("SELECT u FROM UserModel u WHERE (:role = '' OR CAST(u.role AS string) = :role) "
            + "AND (:q = '' OR LOWER(u.username) LIKE CONCAT('%', :q, '%') OR LOWER(u.email) LIKE CONCAT('%', :q, '%'))")
    Page<UserModel> searchUsers(@Param("role") String role, @Param("q") String q, Pageable pageable);

    /** Administradores activos: la columna puede ser null en cuentas viejas, que cuentan como activas. */
    @Query("SELECT COUNT(u) FROM UserModel u WHERE u.role = com.renacer.renacer.app.users.models.Role.ADMIN "
            + "AND (u.active IS NULL OR u.active = true)")
    long countActiveAdmins();

    public Optional<UserModel> findByUsername(String username);

    public Optional<UserModel> findByEmail(String email);
}
