package com.renacer.renacer.app.payments.mercado_pago.services;

import java.math.BigDecimal;
import java.util.Collections;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import com.mercadopago.MercadoPagoConfig;
import com.mercadopago.client.preference.PreferenceClient;
import com.mercadopago.client.preference.PreferenceItemRequest;
import com.mercadopago.client.preference.PreferenceRequest;
import com.mercadopago.resources.preference.Preference;

@Service
public class MercadoPagoService {
    @Value("${mercadopago.credentials.access-token}")
    String accessToken;

    public void initialize() {
        MercadoPagoConfig.setAccessToken(accessToken);
    }

    public String createPreference() throws Exception {
        initialize();
        PreferenceItemRequest item = PreferenceItemRequest.builder()
                .title("prueba")
                .quantity(1)
                .unitPrice(new BigDecimal(100))
                .build();

        PreferenceRequest preferenceRequest = PreferenceRequest.builder()
                .items(Collections.singletonList(item))

                .build();

        PreferenceClient client = new PreferenceClient();

        Preference preference = client.create(preferenceRequest);
        System.out.println(preference);
        return preference.getId();
    }

}