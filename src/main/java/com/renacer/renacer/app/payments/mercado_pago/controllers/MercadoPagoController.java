package com.renacer.renacer.app.payments.mercado_pago.controllers;

import java.util.HashMap;
import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.mercadopago.resources.payment.Payment;
import com.renacer.renacer.app.payments.mercado_pago.models.PreferenceItemRequestParam;
import com.renacer.renacer.app.payments.mercado_pago.services.MercadoPagoService;

import lombok.AllArgsConstructor;

@RestController
@AllArgsConstructor
@RequestMapping("/api/payment/mp")
public class MercadoPagoController {
    private final MercadoPagoService mercadoPagoService;

    @PostMapping("/preference")
    public ResponseEntity<Map<String, String>> postMethodName(@RequestBody PreferenceItemRequestParam[] prefItemReq) {
        try {
            String preferenceId = mercadoPagoService.createPreference(prefItemReq);
            Map<String, String> response = new HashMap<>();
            response.put("preferenceId", preferenceId);
            return new ResponseEntity<>(response, HttpStatus.OK);
        } catch (Exception e) {
            Map<String, String> errorResponse = new HashMap<>();
            errorResponse.put("error", "Error al generar la instancia" + e);
            return new ResponseEntity<>(errorResponse, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    @PostMapping("/notification")
    public ResponseEntity<String> recibirNotificacion(@RequestBody Object payload) {
        System.out.println("Notificación recibida: " + payload);
        Payment payment = new Payment().get
        return ResponseEntity.ok("Recibido");
    }

}
