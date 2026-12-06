package com.renacer.renacer.app.payments.mercado_pago.controllers;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.renacer.renacer.app.orders.models.OrderModel;
import com.renacer.renacer.app.orders.services.OrderService;
import com.renacer.renacer.app.payments.mercado_pago.models.Notification;
import com.renacer.renacer.app.payments.mercado_pago.services.MercadoPagoService;
import com.renacer.renacer.configuration.security.CurrentUser;
import com.renacer.renacer.error.exceptions.BadRequestException;

import lombok.RequiredArgsConstructor;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/payment/mp")
public class MercadoPagoController {
    private final MercadoPagoService mercadoPagoService;
    private final OrderService orderService;
    private final CurrentUser currentUser;

    /**
     * Genera la preferencia de pago del pedido. Los ítems y precios se toman del
     * pedido guardado; si el cliente manda un cuerpo, se ignora.
     */
    @PostMapping("/preference/{id}")
    public ResponseEntity<Map<String, String>> postPreference(@PathVariable UUID id,
            @RequestBody(required = false) Object ignored) {
        OrderModel order = orderService.findOrderById(id);
        // Solo el dueño del pedido (o un admin) puede generar el pago.
        currentUser.checkOwnerOrAdmin(order.getUser().getId());
        Map<String, String> response = new HashMap<>();
        try {
            response.put("preferenceId", mercadoPagoService.createPreference(order));
            return new ResponseEntity<>(response, HttpStatus.OK);
        } catch (BadRequestException e) {
            response.put("error", e.getMessage());
            return new ResponseEntity<>(response, HttpStatus.BAD_REQUEST);
        } catch (Exception e) {
            response.put("error", "Error al generar el pago con Mercado Pago");
            return new ResponseEntity<>(response, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    /**
     * Webhook de Mercado Pago. Acepta el formato nuevo (cuerpo JSON con type y
     * data.id, también repetidos como ?type=&data.id=) y el IPN viejo
     * (?topic=payment&id=). Responde 200 siempre para que MP no reintente avisos
     * que no son de pagos.
     */
    @PostMapping("/notification")
    public ResponseEntity<String> postNotificacion(@RequestBody(required = false) Notification payload,
            @RequestParam(name = "type", required = false) String typeParam,
            @RequestParam(name = "topic", required = false) String topicParam,
            @RequestParam(name = "data.id", required = false) String dataIdParam,
            @RequestParam(name = "id", required = false) String idParam) {

        String type = payload != null && payload.getType() != null ? payload.getType()
                : typeParam != null ? typeParam : topicParam;
        String paymentId = payload != null && payload.getData() != null && payload.getData().getId() != null
                ? payload.getData().getId()
                : dataIdParam != null ? dataIdParam : idParam;

        if (!"payment".equals(type) || paymentId == null) {
            return ResponseEntity.ok("Notificación ignorada");
        }
        try {
            mercadoPagoService.procesarPago(Long.valueOf(paymentId));
        } catch (NumberFormatException e) {
            return ResponseEntity.ok("Notificación ignorada");
        }
        return ResponseEntity.ok("Notificación recibida");
    }

}
