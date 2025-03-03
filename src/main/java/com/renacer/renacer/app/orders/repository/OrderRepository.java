package com.renacer.renacer.app.orders.repository;

import java.util.UUID;

import org.springframework.data.repository.CrudRepository;

import com.renacer.renacer.app.orders.models.OrderModel;

public interface OrderRepository extends CrudRepository<OrderModel, UUID> {


}
