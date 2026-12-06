package com.renacer.renacer.app.payments.mercado_pago.services;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import com.mercadopago.MercadoPagoConfig;
import com.mercadopago.client.payment.PaymentClient;
import com.mercadopago.client.preference.PreferenceBackUrlsRequest;
import com.mercadopago.client.preference.PreferenceItemRequest;
import com.mercadopago.client.preference.PreferencePaymentMethodsRequest;
import com.mercadopago.client.preference.PreferenceRequest;
import com.mercadopago.client.preference.PreferenceClient;
import com.mercadopago.exceptions.MPApiException;
import com.mercadopago.resources.payment.Payment;
import com.mercadopago.resources.preference.Preference;
import com.renacer.renacer.app.orders.models.OrderItemsModel;
import com.renacer.renacer.app.orders.models.OrderModel;
import com.renacer.renacer.app.orders.services.OrderService;
import com.renacer.renacer.error.exceptions.BadRequestException;

import jakarta.annotation.PostConstruct;

@Service
public class MercadoPagoService {
        @Autowired
        private OrderService orderService;

        @Value("${mercadopago.credentials.access-token}")
        private String accessToken;

        /** URL pública del frontend, a donde MP devuelve al comprador. */
        @Value("${application.frontend-url:http://localhost:3000}")
        private String frontendUrl;

        /** URL pública del webhook (backend). Vacía: se usa la configurada en el panel de MP. */
        @Value("${mercadopago.notification-url:}")
        private String notificationUrl;

        @PostConstruct
        public void init() {
                MercadoPagoConfig.setAccessToken(accessToken);
                MercadoPagoConfig.setIntegratorId("dev_07edba6a011111f0bd3732658bf00976");
        }

        /**
         * Crea la preferencia a partir del pedido guardado: los precios salen de la
         * base de datos, no del cliente, y se suman los impuestos para cobrar el total.
         */
        public String createPreference(OrderModel order) throws Exception {
                if (order.isPaid()) {
                        throw new BadRequestException("El pedido ya está pagado");
                }
                if (!order.isControlled()) {
                        throw new BadRequestException("El pedido todavía no fue habilitado para pagar");
                }

                List<PreferenceItemRequest> itemRequests = new ArrayList<>();
                for (OrderItemsModel item : order.getOrderItems()) {
                        itemRequests.add(buildPreferenceItemRequest(item));
                }
                if (order.getTax() > 0) {
                        itemRequests.add(PreferenceItemRequest.builder()
                                        .id("impuestos")
                                        .title("Impuestos")
                                        .quantity(1)
                                        .unitPrice(money(order.getTax()))
                                        .currencyId("ARS")
                                        .build());
                }

                String base = frontendUrl.replaceAll("/+$", "");
                String orderPage = base + "/pedidos/" + order.getId();

                PreferenceRequest.PreferenceRequestBuilder builder = PreferenceRequest.builder()
                                .items(itemRequests)
                                .backUrls(PreferenceBackUrlsRequest.builder()
                                                .success(orderPage)
                                                .pending(orderPage)
                                                .failure(orderPage)
                                                .build())
                                .statementDescriptor("Renacer - Velas y Aromas")
                                .paymentMethods(PreferencePaymentMethodsRequest.builder()
                                                .installments(6)
                                                .build())
                                .externalReference(order.getId().toString());

                // MP rechaza auto_return si la URL de vuelta no es pública (p. ej. localhost):
                // "auto_return invalid. back_url.success must be defined".
                if (isPublicUrl(base)) {
                        builder.autoReturn("approved");
                }
                if (notificationUrl != null && !notificationUrl.isBlank()) {
                        builder.notificationUrl(notificationUrl);
                }

                try {
                        Preference preference = new PreferenceClient().create(builder.build());
                        return preference.getId();
                } catch (MPApiException e) {
                        System.err.println("Mercado Pago rechazó la preferencia: "
                                        + e.getApiResponse().getContent());
                        throw e;
                }
        }

        private PreferenceItemRequest buildPreferenceItemRequest(OrderItemsModel item) {
                var product = item.getProduct();
                String picture = product.getImages() != null && !product.getImages().isEmpty()
                                ? product.getImages().get(0)
                                : null;
                return PreferenceItemRequest.builder()
                                .id(product.getId().toString())
                                .title(product.getName())
                                .description(product.getDescription())
                                .pictureUrl(picture != null && picture.startsWith("http") ? picture : null)
                                .quantity(item.getQuantity())
                                .unitPrice(money(item.getPrice()))
                                .currencyId("ARS")
                                .build();
        }

        private static BigDecimal money(float value) {
                return BigDecimal.valueOf(value).setScale(2, RoundingMode.HALF_UP);
        }

        private static boolean isPublicUrl(String url) {
                return url.startsWith("https://") && !url.contains("localhost") && !url.contains("127.0.0.1");
        }

        /**
         * Procesa un aviso de pago. Siempre consulta el pago a la API de MP: el aviso
         * en sí no es confiable.
         */
        public void procesarPago(Long paymentId) {
                try {
                        Payment payment = new PaymentClient().get(paymentId);

                        UUID orderId;
                        try {
                                orderId = UUID.fromString(payment.getExternalReference());
                        } catch (IllegalArgumentException | NullPointerException e) {
                                System.err.println("El externalReference no es un UUID válido: "
                                                + payment.getExternalReference());
                                return;
                        }

                        orderService.updateOrderForTransactionPayment(orderId, paymentId.toString());

                        if ("approved".equals(payment.getStatus())) {
                                OrderModel order = orderService.findOrderById(orderId);
                                BigDecimal paid = payment.getTransactionAmount();
                                // Margen de unos centavos por el redondeo de los float del pedido.
                                if (paid == null || paid.add(new BigDecimal("0.05")).compareTo(money(order.getTotal())) < 0) {
                                        System.err.println("Pago " + paymentId + " por " + paid
                                                        + " menor al total del pedido " + orderId);
                                        return;
                                }
                                orderService.updateOrderForPaidStatus(orderId);
                        }
                } catch (Exception e) {
                        // Loguear el error sin exponer detalles sensibles
                        System.err.println("Error al procesar la notificación de pago: " + e.getMessage());
                }
        }

}
