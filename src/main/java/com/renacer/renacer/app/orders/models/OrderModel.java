package com.renacer.renacer.app.orders.models;

import java.util.Date;
import java.util.List;
import java.util.UUID;

import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import com.fasterxml.jackson.annotation.JsonManagedReference;
import com.renacer.renacer.app.users.models.UserModel;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
@Entity
@Table(name = "orders")
public class OrderModel {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @NotNull(message = "subTotal is required")
    @Column(name = "subtotal")
    private float subTotal;

    @NotNull(message = "tax is required")
    private float tax;

    @NotNull(message = "total is required")
    private float total;

    @NotNull(message = "itemsInOrder is required")
    @Column(name = "items_in_order")
    private int itemsInOrder;

    @NotNull(message = "isPaid is required")
    @Column(columnDefinition = "BOOLEAN DEFAULT false")
    private boolean isPaid;

    @CreationTimestamp
    private Date created_at;

    @UpdateTimestamp
    private Date updated_at;

    @ManyToOne()
    @JoinColumn(name = "user_id")
    private UserModel user;

    @OneToMany(mappedBy = "order", cascade = CascadeType.ALL, orphanRemoval = true)
    @JsonManagedReference("order-items")
    private List<OrderItemsModel> orderItems;

    @OneToOne(mappedBy = "order", cascade = CascadeType.ALL, orphanRemoval = true)
    @JsonManagedReference("order-address")
    private OrderAddressModel orderAddress;

    public void associateRelations() {
        if (orderItems != null) {
            for (OrderItemsModel item : orderItems) {
                item.setOrder(this);
            }
        }
        if (orderAddress != null) {
            orderAddress.setOrder(this);
        }
    }
}
