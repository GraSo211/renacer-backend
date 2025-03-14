package com.renacer.renacer.app.payments.mercado_pago.services;

import java.util.ArrayList;
import java.util.List;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import com.mercadopago.MercadoPagoConfig;
import com.mercadopago.client.preference.PreferenceBackUrlsRequest;
import com.mercadopago.client.preference.PreferenceClient;
import com.mercadopago.client.preference.PreferenceItemRequest;
import com.mercadopago.client.preference.PreferenceRequest;
import com.mercadopago.resources.preference.Preference;
import com.renacer.renacer.app.payments.mercado_pago.models.PreferenceItemRequestParam;

@Service
public class MercadoPagoService {

        @Value("${mercadopago.credentials.access-token}")
        String accessToken;

        public void initialize() {
                MercadoPagoConfig.setAccessToken(accessToken);
        }

        public String createPreference(PreferenceItemRequestParam[] preferenceItemRequests) throws Exception {
                initialize();

                List<PreferenceItemRequest> itemRequests = new ArrayList<>();
                for (PreferenceItemRequestParam itemRequest : preferenceItemRequests) {
                        itemRequests.add(buildPreferenceItemRequest(itemRequest));
                }

                PreferenceRequest preferenceRequest = PreferenceRequest.builder()
                                .items(itemRequests)
                                .backUrls(
                                                PreferenceBackUrlsRequest.builder()
                                                                .success("http://localhost:8080/pedidos")
                                                                .build())
                                .autoReturn("approved")
                                .build();

                PreferenceClient client = new PreferenceClient();

                Preference preference = client.create(preferenceRequest);

                return preference.getId();
        }

        public PreferenceItemRequest buildPreferenceItemRequest(PreferenceItemRequestParam prefItemRequest) {
                return PreferenceItemRequest.builder()
                                .id(prefItemRequest.getId())
                                .title(prefItemRequest.getTitle())
                                .quantity(prefItemRequest.getQuantity())
                                .description(prefItemRequest.getDescription())
                                .pictureUrl(
                                                prefItemRequest.getPictureUrl())
                                .unitPrice(prefItemRequest.getUnitPrice())
                                .currencyId("ARS")
                                .build();

        }
}
