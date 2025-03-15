package com.renacer.renacer.app.payments.mercado_pago.services;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import com.mercadopago.MercadoPagoConfig;
import com.mercadopago.client.payment.PaymentClient;
import com.mercadopago.client.preference.PreferenceBackUrlsRequest;
import com.mercadopago.client.preference.PreferenceClient;
import com.mercadopago.client.preference.PreferenceItemRequest;
import com.mercadopago.client.preference.PreferencePaymentMethodsRequest;
import com.mercadopago.client.preference.PreferenceRequest;
import com.mercadopago.resources.payment.Payment;
import com.mercadopago.resources.preference.Preference;
import com.renacer.renacer.app.orders.services.OrderService;
import com.renacer.renacer.app.payments.mercado_pago.models.Notification;
import com.renacer.renacer.app.payments.mercado_pago.models.PreferenceItemRequestParam;

import jakarta.annotation.PostConstruct;

@Service

public class MercadoPagoService {
        @Autowired
        private OrderService orderService;
        @Value("${mercadopago.credentials.access-token}")
        private String accessToken;

        @PostConstruct
        public void init() {
                MercadoPagoConfig.setAccessToken(accessToken);
                MercadoPagoConfig.setIntegratorId("dev_07edba6a011111f0bd3732658bf00976");
        }

        public String createPreference(PreferenceItemRequestParam[] preferenceItemRequests, String orderId)
                        throws Exception {

                List<PreferenceItemRequest> itemRequests = new ArrayList<>();
                for (PreferenceItemRequestParam itemRequest : preferenceItemRequests) {
                        itemRequests.add(buildPreferenceItemRequest(itemRequest));
                }

                PreferenceRequest preferenceRequest = PreferenceRequest.builder()
                                .items(itemRequests)
                                .backUrls(
                                                PreferenceBackUrlsRequest.builder()
                                                                .success("http://localhost:8080/pedidos")
                                                                .pending("http://localhost:8080/pedidos")
                                                                .failure("http://localhost:8080/")
                                                                .build())
                                .autoReturn("approved")
                                .statementDescriptor("Renacer - Velas y Aromas")
                                .paymentMethods(
                                                PreferencePaymentMethodsRequest.builder()
                                                                .installments(6)
                                                                .build())

                                .externalReference(orderId)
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

        public void recibirNotificacion(Notification payload) {
                try {
                        Long paymentId = payload.getData().getId();
                        PaymentClient paymentClient = new PaymentClient();
                        Payment payment = paymentClient.get(paymentId);

                        String externalReference = payment.getExternalReference();
                        UUID orderId;

                        try {
                                orderId = UUID.fromString(externalReference);
                        } catch (IllegalArgumentException e) {
                                System.err.println("El externalReference no es un UUID válido: " + externalReference);
                                return;
                        }

                        orderService.updateOrderForTransactionPayment(orderId, paymentId.toString());

                        if ("approved".equals(payment.getStatus())) {
                                orderService.updateOrderForPaidStatus(orderId);
                        }
                } catch (Exception e) {
                        // Loguear el error sin exponer detalles sensibles
                        System.err.println("Error al procesar la notificación de pago: " + e.getMessage());
                }
        }

}
