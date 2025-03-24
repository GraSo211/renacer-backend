package com.renacer.renacer.app.orders.repository;

import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.data.repository.query.Param;

import com.renacer.renacer.app.orders.models.OrderModel;

public interface OrderRepository extends CrudRepository<OrderModel, UUID> {

    @Query("SELECT o FROM OrderModel o")
    Page<OrderModel> findAllOrdersPaginated(Pageable pageable);

    @Query("SELECT o FROM OrderModel o WHERE o.user.id = :userId")
    public Iterable<OrderModel> findOrdersByUser(@Param("userId") UUID userId);

    
}
