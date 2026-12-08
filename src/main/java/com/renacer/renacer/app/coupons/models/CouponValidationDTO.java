package com.renacer.renacer.app.coupons.models;

/** Lo único que ve el cliente de un cupón: el código y cuánto descuenta. */
public record CouponValidationDTO(String code, int percent) {
}
