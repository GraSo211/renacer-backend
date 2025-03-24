package com.renacer.renacer.app.orders.services;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import com.renacer.renacer.app.orders.models.DTOs.OrderDTO;
import com.renacer.renacer.app.orders.models.DTOs.OrderItemDTO;
import com.renacer.renacer.app.orders.models.OrderItemsModel;
import com.renacer.renacer.app.orders.models.OrderModel;
import com.renacer.renacer.app.orders.models.OrderProofOfPaymentModel;
import com.renacer.renacer.app.orders.repository.OrderProofOfPaymentRepository;
import com.renacer.renacer.app.orders.repository.OrderRepository;
import com.renacer.renacer.app.products.models.ProductModel;
import com.renacer.renacer.app.products.repository.ProductRepository;
import com.renacer.renacer.app.users.models.UserModel;
import com.renacer.renacer.app.users.repository.UserRepository;
import com.renacer.renacer.error.exceptions.NotFoundException;
import com.renacer.renacer.util.cloudinary.CloudinaryService;

import lombok.AllArgsConstructor;

@Service
@AllArgsConstructor
public class OrderService {
    private final OrderRepository orderRepository;
    private final OrderProofOfPaymentRepository orderProofOfPaymentRepository;
    private final CloudinaryService cloudinaryService;
    private final UserRepository userRepository;
    private final ProductRepository productRepository;

    public Iterable<OrderModel> findAllOrders() {
        return orderRepository.findAll();
    }

    public Iterable<OrderModel> findAllPaginatedOrders(Pageable pageable) {
        return orderRepository.findAllOrdersPaginated(pageable);
    }

    public OrderModel findOrderById(UUID id) {
        return orderRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Order", id.toString()));
    }

    public Iterable<OrderModel> findOrdersByUser(UUID id) {
        return orderRepository.findOrdersByUser(id);
    }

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

    public OrderModel updateOrderForTransactionPayment(UUID id, String transactionId) {
        OrderModel orderFinded = findOrderById(id);
        orderFinded.setTransactionId(transactionId);

        return orderRepository.save(orderFinded);
    }

    public OrderModel updateOrderForPaidStatus(UUID id) {
        OrderModel orderFinded = findOrderById(id);
        orderFinded.setPaid(true);
        return orderRepository.save(orderFinded);
    }

    public OrderProofOfPaymentModel saveProofOfPayment(MultipartFile comprobante, UUID orderId) {
        OrderProofOfPaymentModel orderProofOfPaymentModel = new OrderProofOfPaymentModel();
        String url = cloudinaryService.uploadFile(comprobante, "image", "renacer/comprobantes");

        orderProofOfPaymentModel.setComprobante(url);

        OrderModel order = findOrderById(orderId);
        orderProofOfPaymentModel.setOrderModel(order);

        return orderProofOfPaymentRepository.save(orderProofOfPaymentModel);

    }

    public OrderModel updateOrderControlled(UUID id, boolean estado) {
        OrderModel orderModel = findOrderById(id);
        orderModel.setControlled(estado);
        return orderRepository.save(orderModel);
    }

    /*
     * public void deleteOrderByUser(UUID id) {
     * orderRepository.deleteByUser_Id(id);
     * 
     * }
     */

}