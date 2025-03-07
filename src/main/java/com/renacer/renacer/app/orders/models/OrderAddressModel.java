package com.renacer.renacer.app.orders.models;

import java.util.UUID;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import lombok.Data;

@Data
@Entity
@Table(name = "order_address")
public class OrderAddressModel {
    @Id
    private UUID id;

    private String nombre;
    private String apellido;
    private String direccion;
    private String codigoPostal;
    private String ciudad;
    private String provincia;
    private String pais;
    private String telefono;

    @OneToOne
    private OrderModel order;

}
