package com.renacer.renacer.app.orders.services;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import com.renacer.renacer.app.orders.models.DTOs.OrderDTO;
import com.renacer.renacer.app.orders.models.DTOs.OrderItemDTO;
import com.renacer.renacer.app.orders.models.OrderItemsModel;
import com.renacer.renacer.app.coupons.models.CouponModel;
import com.renacer.renacer.app.coupons.services.CouponService;
import com.renacer.renacer.app.orders.models.OrderModel;
import com.renacer.renacer.app.orders.models.OrderStatus;
import com.renacer.renacer.app.orders.models.OrderProofOfPaymentModel;
import com.renacer.renacer.app.orders.repository.OrderProofOfPaymentRepository;
import com.renacer.renacer.app.orders.repository.OrderRepository;
import com.renacer.renacer.app.products.models.ProductModel;
import com.renacer.renacer.app.products.repository.ProductRepository;
import com.renacer.renacer.app.users.models.UserModel;
import com.renacer.renacer.app.users.repository.UserRepository;
import com.renacer.renacer.error.exceptions.BadRequestException;
import com.renacer.renacer.error.exceptions.NotFoundException;
import com.renacer.renacer.error.exceptions.PriceChangedException;
import com.renacer.renacer.util.cloudinary.CloudinaryService;

import lombok.AllArgsConstructor;

@Service
@AllArgsConstructor
public class OrderService {
    /** IVA aplicado sobre el subtotal. El front solo lo usa para mostrar un estimado. */
    static final BigDecimal TAX_RATE = new BigDecimal("0.15");

    private final OrderRepository orderRepository;
    private final OrderProofOfPaymentRepository orderProofOfPaymentRepository;
    private final CloudinaryService cloudinaryService;
    private final UserRepository userRepository;
    private final ProductRepository productRepository;
    private final CouponService couponService;

    public Iterable<OrderModel> findAllOrders() {
        return orderRepository.findAll();
    }

    public Iterable<OrderModel> findAllPaginatedOrders(Pageable pageable) {
        return orderRepository.findAllOrdersPaginated(pageable);
    }

    /** Listado paginado del administrador, filtrado por estado y búsqueda. */
    public Iterable<OrderModel> searchOrders(String status, String q, Pageable pageable) {
        String normalizedStatus = switch (status == null ? "" : status.toUpperCase()) {
            case "PENDING" -> "PENDING";
            case "SETTLED" -> "SETTLED";
            default -> "ALL";
        };
        String normalizedQuery = q == null ? "" : q.trim().toLowerCase();
        return orderRepository.searchOrders(normalizedStatus, normalizedQuery, pageable);
    }

    public java.util.List<OrderProofOfPaymentModel> findProofsOfPayment(UUID orderId) {
        return orderProofOfPaymentRepository.findByOrderId(orderId);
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
        if (requested.stream().anyMatch(item -> item.getProduct() == null)) {
            throw new BadRequestException("Cada ítem del pedido debe indicar un producto");
        }
        if (requested.stream().anyMatch(item -> item.getQuantity() <= 0)) {
            throw new BadRequestException("La cantidad de cada producto debe ser mayor a cero");
        }

        OrderModel orderModel = new OrderModel();

        // set Usuario
        UserModel userModel = userRepository.findById(orderDTO.getUser())
                .orElseThrow(() -> new NotFoundException("user", String.valueOf(orderDTO.getUser())));
        orderModel.setUser(userModel);

        // Productos pedidos y cantidad total por producto (un mismo producto puede venir en varios
        // ítems, con distinto color o aroma).
        Map<UUID, ProductModel> products = new LinkedHashMap<>();
        Map<UUID, Long> quantityByProduct = new HashMap<>();
        for (OrderItemDTO item : requested) {
            products.computeIfAbsent(item.getProduct(), id -> productRepository.findById(id)
                    .orElseThrow(() -> new NotFoundException("Product", id.toString())));
            quantityByProduct.merge(item.getProduct(), (long) item.getQuantity(), Long::sum);
        }

        // Precio vigente de cada producto (oferta incluida), tomado una sola vez para todo el pedido.
        Map<UUID, BigDecimal> unitPrices = new HashMap<>();
        for (ProductModel product : products.values()) {
            Double finalPrice = product.getFinalPrice();
            if (finalPrice == null) {
                throw new BadRequestException(product.getName() + " no está disponible");
            }
            long stock = product.getStock() == null ? 0 : product.getStock();
            if (quantityByProduct.get(product.getId()) > stock) {
                throw new BadRequestException(stock == 0
                        ? product.getName() + " está agotado"
                        : "Solo quedan " + stock + " unidades de " + product.getName());
            }
            unitPrices.put(product.getId(), money(finalPrice));
        }

        // Si el cliente mandó el precio que vio y ya no es el vigente, no se crea el pedido.
        List<String> changed = new ArrayList<>();
        for (OrderItemDTO item : requested) {
            ProductModel product = products.get(item.getProduct());
            if (item.getExpectedPrice() != null
                    && money(item.getExpectedPrice()).compareTo(unitPrices.get(product.getId())) != 0
                    && !changed.contains(product.getName())) {
                changed.add(product.getName());
            }
        }
        if (!changed.isEmpty()) {
            Map<UUID, Double> current = new HashMap<>();
            unitPrices.forEach((id, price) -> current.put(id, price.doubleValue()));
            String who = changed.size() == 1
                    ? "El precio de " + changed.get(0) + " cambió"
                    : "Los precios de " + String.join(", ", changed) + " cambiaron";
            throw new PriceChangedException(who + ". Revisá el total antes de confirmar.", current);
        }

        // Cupón: se consume recién ahora, con el pedido ya validado. Si algo falla después,
        // la transacción se deshace y el uso vuelve a quedar disponible.
        int discountPercent = 0;
        if (orderDTO.getCouponCode() != null && !orderDTO.getCouponCode().isBlank()) {
            CouponModel coupon = couponService.redeem(orderDTO.getCouponCode());
            discountPercent = coupon.getPercent();
            orderModel.setCouponCode(coupon.getCode());
            orderModel.setDiscountPercent(discountPercent);
        }

        List<OrderItemsModel> orderItemsModels = new ArrayList<>();
        BigDecimal subTotal = BigDecimal.ZERO;
        long itemsInOrder = 0;
        for (OrderItemDTO orderItemDTO : requested) {
            ProductModel productModel = products.get(orderItemDTO.getProduct());
            // El descuento se aplica al precio unitario de cada ítem: así el subtotal, los
            // impuestos, el total y lo que cobra Mercado Pago salen siempre de los mismos números.
            BigDecimal unitPrice = discountedUnitPrice(unitPrices.get(productModel.getId()), discountPercent);
            OrderItemsModel orderItems = new OrderItemsModel();
            orderItems.setQuantity(orderItemDTO.getQuantity());
            orderItems.setPrice(unitPrice.floatValue());
            subTotal = subTotal.add(unitPrice.multiply(BigDecimal.valueOf(orderItemDTO.getQuantity())));
            itemsInOrder += orderItemDTO.getQuantity();
            orderItems.setColor(orderItemDTO.getColor());
            orderItems.setAroma(orderItemDTO.getAroma());
            orderItems.setProduct(productModel);
            orderItems.setOrder(orderModel);
            orderItemsModels.add(orderItems);
        }
        orderModel.setOrderItems(orderItemsModels);
        BigDecimal tax = money(subTotal.multiply(TAX_RATE));
        orderModel.setSubTotal(subTotal.floatValue());
        orderModel.setTax(tax.floatValue());
        orderModel.setTotal(subTotal.add(tax).floatValue());
        // Acotado por el stock de cada producto, así que entra en un int.
        orderModel.setItemsInOrder(Math.toIntExact(itemsInOrder));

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

    public OrderModel updateOrderStatus(UUID id, OrderStatus status) {
        OrderModel orderModel = findOrderById(id);
        orderModel.setStatus(status);
        return orderRepository.save(orderModel);
    }

    static BigDecimal discountedUnitPrice(BigDecimal unitPrice, int discountPercent) {
        if (discountPercent <= 0) {
            return unitPrice;
        }
        return money(unitPrice.multiply(BigDecimal.valueOf(100 - discountPercent)).divide(BigDecimal.valueOf(100)));
    }

    /** Redondea a centavos (HALF_UP). */
    private static BigDecimal money(double value) {
        return money(BigDecimal.valueOf(value));
    }

    private static BigDecimal money(BigDecimal value) {
        return value.setScale(2, RoundingMode.HALF_UP);
    }

    /*
     * public void deleteOrderByUser(UUID id) {
     * orderRepository.deleteByUser_Id(id);
     * 
     * }
     */

}