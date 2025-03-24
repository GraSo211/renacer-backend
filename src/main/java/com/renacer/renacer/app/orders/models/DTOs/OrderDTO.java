package com.renacer.renacer.app.orders.models.DTOs;

import java.util.List;
import java.util.UUID;

import com.renacer.renacer.app.orders.models.OrderAddressModel;

import lombok.Data;

@Data
public class OrderDTO {

    private float subTotal;

    private float tax;

    private float total;

    private int itemsInOrder;

    private boolean isPaid = false;

    private UUID user;

    private List<OrderItemDTO> orderItems;

    private OrderAddressModel orderAddress;

    private boolean controlled = false;
}
