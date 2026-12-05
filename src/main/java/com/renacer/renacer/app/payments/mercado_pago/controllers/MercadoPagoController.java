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
import org.springframework.web.bind.annotation.RestController;

import com.renacer.renacer.app.orders.services.OrderService;
import com.renacer.renacer.app.payments.mercado_pago.models.Notification;
import com.renacer.renacer.app.payments.mercado_pago.models.PreferenceItemRequestParam;
import com.renacer.renacer.app.payments.mercado_pago.services.MercadoPagoService;
import com.renacer.renacer.configuration.security.CurrentUser;

import lombok.RequiredArgsConstructor;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/payment/mp")
public class MercadoPagoController {
    private final MercadoPagoService mercadoPagoService;
    private final OrderService orderService;
    private final CurrentUser currentUser;

    @PostMapping("/preference/{id}")
    public ResponseEntity<Map<String, String>> postPreference(@PathVariable UUID id,
            @RequestBody PreferenceItemRequestParam[] prefItemReq) {
        // Solo el dueño del pedido (o un admin) puede generar el pago.
        currentUser.checkOwnerOrAdmin(orderService.findOrderById(id).getUser().getId());
        try {
            String preferenceId = mercadoPagoService.createPreference(prefItemReq, id.toString());
            Map<String, String> response = new HashMap<>();
            response.put("preferenceId", preferenceId);
            return new ResponseEntity<>(response, HttpStatus.OK);
        } catch (Exception e) {
            Map<String, String> errorResponse = new HashMap<>();
            errorResponse.put("error", "Error al generar la instancia");
            return new ResponseEntity<>(errorResponse, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    @PostMapping("/notification")
    public ResponseEntity<String> postNotificacion(@RequestBody Notification payload) {
        try {
            System.out.println("Notificación recibida: " + payload);
            mercadoPagoService.recibirNotificacion(payload);
            return ResponseEntity.ok("Notificacion Recibida");
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Error al procesar la notificación");
        }

    }

}
