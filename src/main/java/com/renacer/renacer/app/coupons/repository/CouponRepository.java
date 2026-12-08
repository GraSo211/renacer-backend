package com.renacer.renacer.app.coupons.repository;

import java.time.Instant;
import java.util.Optional;
import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.data.repository.query.Param;

import com.renacer.renacer.app.coupons.models.CouponModel;

public interface CouponRepository extends CrudRepository<CouponModel, UUID> {

    @Query("SELECT c FROM CouponModel c")
    Page<CouponModel> findAllPaginated(Pageable pageable);

    Optional<CouponModel> findByCode(String code);

    /**
     * Suma un uso solo si el cupón sigue vigente. Es atómico: dos pedidos a la vez
     * no pueden pasarse del tope. Devuelve 1 si lo canjeó y 0 si ya no era válido.
     */
    @Modifying(clearAutomatically = true)
    @Query("UPDATE CouponModel c SET c.usedCount = c.usedCount + 1 WHERE c.id = :id AND c.active = true "
            + "AND (c.maxUses IS NULL OR c.usedCount < c.maxUses) "
            + "AND (c.expiresAt IS NULL OR c.expiresAt > :now)")
    int redeem(@Param("id") UUID id, @Param("now") Instant now);
}
