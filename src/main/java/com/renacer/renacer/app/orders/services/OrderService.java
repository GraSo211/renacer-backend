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
import com.renacer.renacer.error.exceptions.BadRequestException;
import com.renacer.renacer.error.exceptions.NotFoundException;
import com.renacer.renacer.util.cloudinary.CloudinaryService;

import lombok.AllArgsConstructor;

@Service
@AllArgsConstructor
public class OrderService {
    /** IVA aplicado sobre el subtotal. */
    static final double TAX_RATE = 0.15;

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
        List<OrderItemDTO> requested = orderDTO.getOrderItems();
        if (requested == null || requested.isEmpty()) {
            throw new BadRequestException("El pedido no tiene productos");
        }
        if (requested.stream().anyMatch(item -> item.getQuantity() <= 0)) {
            throw new BadRequestException("La cantidad de cada producto debe ser mayor a cero");
        }

        OrderModel orderModel = new OrderModel();

        // set Usuario
        UserModel userModel = userRepository.findById(orderDTO.getUser())
                .orElseThrow(() -> new NotFoundException("user", orderDTO.getUser().toString()));
        orderModel.setUser(userModel);

        // Ítems con el precio vigente de cada producto (oferta incluida); el cliente no manda precios.
        List<OrderItemsModel> orderItemsModels = new ArrayList<>();
        double subTotal = 0;
        int itemsInOrder = 0;
        for (OrderItemDTO orderItemDTO : requested) {
            ProductModel productModel = productRepository.findById(orderItemDTO.getProduct())
                    .orElseThrow(() -> new NotFoundException("Product", orderItemDTO.getProduct().toString()));
            OrderItemsModel orderItems = new OrderItemsModel();
            orderItems.setQuantity(orderItemDTO.getQuantity());
            double unitPrice = productModel.getFinalPrice();
            orderItems.setPrice((float) unitPrice);
            subTotal += unitPrice * orderItemDTO.getQuantity();
            itemsInOrder += orderItemDTO.getQuantity();
            orderItems.setColor(orderItemDTO.getColor());
            orderItems.setAroma(orderItemDTO.getAroma());
            orderItems.setProduct(productModel);
            orderItems.setOrder(orderModel);
            orderItemsModels.add(orderItems);
        }
        orderModel.setOrderItems(orderItemsModels);
        double tax = subTotal * TAX_RATE;
        orderModel.setSubTotal((float) subTotal);
        orderModel.setTax((float) tax);
        orderModel.setTotal((float) (subTotal + tax));
        orderModel.setItemsInOrder(itemsInOrder);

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