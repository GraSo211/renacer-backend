package com.renacer.renacer.app.coupons.models;

import java.time.Instant;
import java.util.Date;
import java.util.UUID;

import org.hibernate.annotations.CreationTimestamp;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Data;

/** Cupón de descuento porcentual que el cliente ingresa al generar el pedido. */
@Data
@Entity
@Table(name = "coupons")
public class CouponModel {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    /** Siempre en mayúsculas y sin espacios. */
    @Column(nullable = false, unique = true)
    private String code;

    /** De 1 a 90. Se descuenta de cada precio unitario. */
    @Column(nullable = false)
    private int percent;

    /** Sin fecha: no vence. */
    private Instant expiresAt;

    /** Sin tope: se puede usar sin límite. */
    private Integer maxUses;

    @Column(nullable = false)
    private int usedCount = 0;

    @Column(nullable = false)
    private boolean active = true;

    @CreationTimestamp
    private Date createdAt;
}
