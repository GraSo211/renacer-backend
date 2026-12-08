package com.renacer.renacer.app.orders.models.DTOs;

import java.util.List;
import java.util.UUID;

import com.renacer.renacer.app.orders.models.OrderAddressModel;

import lombok.Data;

/**
 * Pedido tal como lo envía el cliente. Precios, subtotal, impuestos y total no se aceptan:
 * los calcula OrderService con el precio vigente de cada producto.
 */
@Data
public class OrderDTO {

    private boolean isPaid = false;

    private UUID user;

    private List<OrderItemDTO> orderItems;

    private OrderAddressModel orderAddress;

    private boolean controlled = false;

    /** Código de cupón opcional; el descuento lo define el cupón, no el cliente. */
    private String couponCode;
}
