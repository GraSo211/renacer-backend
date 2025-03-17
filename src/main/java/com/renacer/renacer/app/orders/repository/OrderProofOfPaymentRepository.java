package com.renacer.renacer.app.orders.repository;


import java.util.UUID;

import org.springframework.data.repository.CrudRepository;

import com.renacer.renacer.app.orders.models.OrderProofOfPaymentModel;


public interface OrderProofOfPaymentRepository extends CrudRepository<OrderProofOfPaymentModel, UUID>{

}