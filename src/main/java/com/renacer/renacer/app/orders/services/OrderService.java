package com.renacer.renacer.app.orders.services;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.renacer.renacer.app.orders.models.DTOs.OrderDTO;
import com.renacer.renacer.app.orders.models.DTOs.OrderItemDTO;
import com.renacer.renacer.app.orders.models.OrderItemsModel;
import com.renacer.renacer.app.orders.models.OrderModel;
import com.renacer.renacer.app.orders.repository.OrderRepository;
import com.renacer.renacer.app.products.models.ProductModel;
import com.renacer.renacer.app.products.repository.ProductRepository;
import com.renacer.renacer.app.users.models.UserModel;
import com.renacer.renacer.app.users.repository.UserRepository;
import com.renacer.renacer.error.exceptions.NotFoundException;

import lombok.AllArgsConstructor;

@Service
@AllArgsConstructor
public class OrderService {
    private final OrderRepository orderRepository;
    private final UserRepository userRepository;
    private final ProductRepository productRepository;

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
    public OrderModel saveOrder(OrderDTO orderDTO) {
        OrderModel orderModel = new OrderModel();
        orderModel.setSubTotal(orderDTO.getSubTotal());
        orderModel.setTax(orderDTO.getTax());
        orderModel.setTotal(orderDTO.getTotal());
        orderModel.setItemsInOrder(orderDTO.getItemsInOrder());

        // set Usuario
        UserModel userModel = userRepository.findById(orderDTO.getUser())
                .orElseThrow(() -> new NotFoundException("user", orderDTO.getUser().toString()));
        orderModel.setUser(userModel);

        // set order item
        List<OrderItemsModel> orderItemsModels = new ArrayList<>();
        for (OrderItemDTO orderItemDTO : orderDTO.getOrderItems()) {
            ProductModel productModel = productRepository.findById(orderItemDTO.getProduct())
                    .orElseThrow(() -> new NotFoundException("Product", orderItemDTO.getProduct().toString()));
            OrderItemsModel orderItems = new OrderItemsModel();
            orderItems.setQuantity(orderItemDTO.getQuantity());
            orderItems.setPrice(orderItemDTO.getPrice());
            orderItems.setColor(orderItemDTO.getColor());
            orderItems.setAroma(orderItemDTO.getAroma());
            orderItems.setProduct(productModel);
            orderItems.setOrder(orderModel);
            orderItemsModels.add(orderItems);
        }
        orderModel.setOrderItems(orderItemsModels);

        // set address
        orderModel.setOrderAddress(orderDTO.getOrderAddress());
        if (orderModel.getOrderAddress() != null) {
            orderModel.getOrderAddress().setOrder(orderModel);
        }

        return orderRepository.save(orderModel);
    }

    /*
     * ;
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