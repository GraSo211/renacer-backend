package com.renacer.renacer.app.payments.mercado_pago.models;

import java.math.BigDecimal;

import lombok.AllArgsConstructor;
import lombok.Data;

@AllArgsConstructor
@Data
public class PreferenceItemRequestParam {
    private String id;
    private String title;
    private String currencyId; // currency_id
    private String pictureUrl; // picture_url
    private String description;
    private String categoryId; // category_id
    private int quantity;
    private BigDecimal unitPrice; // unit_price
}
