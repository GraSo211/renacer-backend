package com.renacer.renacer.app.orders.models;

import java.util.Date;
import java.util.List;
import java.util.UUID;

import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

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
import jakarta.transaction.Transactional;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
@Entity
@Table(name = "orders")
@Transactional
public class OrderModel {
    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    private UUID id;

    @NotBlank(message = "subTotal is required")
    private float subTotal;

    @NotBlank(message = "tax is required")
    private float tax;

    @NotBlank(message = "total is required")
    private float total;

    @NotBlank(message = "itemsInOrder is required")
    @Column(name = "items_in_order")
    private int itemsInOrder;

    @NotBlank(message = "isPaid is required")
    private boolean isPaid;

    @CreationTimestamp
    private Date created_at;

    @UpdateTimestamp
    private Date updated_at;

    @ManyToOne()
    @JoinColumn(name = "user_id")
    private UserModel user;

    @OneToMany(mappedBy = "order", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<OrderItemsModel> orderItems;

    @OneToOne
    private OrderAddressModel orderAddress;

}
