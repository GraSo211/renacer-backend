package com.renacer.renacer.app.orders.services;

import java.util.UUID;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.renacer.renacer.app.orders.models.OrderModel;
import com.renacer.renacer.app.orders.repository.OrderRepository;
import com.renacer.renacer.error.exceptions.NotFoundException;

import lombok.AllArgsConstructor;

@Service
@AllArgsConstructor
public class OrderService {
    private final OrderRepository orderRepository;


    public Iterable<OrderModel> findAllOrders() {
        return orderRepository.findAll();
    }

    public OrderModel findOrderById(UUID id) {
        return orderRepository.findByIdWithProducts(id)
                .orElseThrow(() -> new NotFoundException("Order", id.toString()));
    }

    /*
     * public OrderModel findOrderByUser(UUID id) {
     * return orderRepository.findByUser_Id(id)
     * .orElseThrow(() -> new NotFoundException("Order", id.toString()));
     * }
     */
    @Transactional
    public OrderModel saveOrder(OrderModel orderModel) {
        

        return orderRepository.save(orderModel);
    }

    /*
     * public OrderModel updateOrder(UUID id, OrderModel order) {
     * OrderModel orderFinded = findOrderByUser(id);
     * orderFinded.setSubTotal(order.getSubTotal());
     * orderFinded.setTax( order.getTax());
     * orderFinded.setTotal(order.getTotal());
     * orderFinded.setItemsInOrder(order.getItemsInOrder());
     * return orderRepository.save(orderFinded);
     * }
     */

    /*
     * public void deleteOrderByUser(UUID id) {
     * orderRepository.deleteByUser_Id(id);
     * 
     * }
     */

}