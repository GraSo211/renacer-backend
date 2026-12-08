package com.renacer.renacer.app.orders.repository;


import java.util.List;
import java.util.UUID;

import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import org.springframework.data.repository.CrudRepository;

import com.renacer.renacer.app.orders.models.OrderProofOfPaymentModel;


public interface OrderProofOfPaymentRepository extends CrudRepository<OrderProofOfPaymentModel, UUID>{

    @Query("SELECT p FROM OrderProofOfPaymentModel p WHERE p.orderModel.id = :orderId")
    List<OrderProofOfPaymentModel> findByOrderId(@Param("orderId") UUID orderId);

}