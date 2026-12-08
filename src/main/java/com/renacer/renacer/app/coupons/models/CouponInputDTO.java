package com.renacer.renacer.app.coupons.models;

import java.time.Instant;

import lombok.Data;

@Data
public class CouponInputDTO {
    private String code;
    private Integer percent;
    private Instant expiresAt;
    private Integer maxUses;
}
