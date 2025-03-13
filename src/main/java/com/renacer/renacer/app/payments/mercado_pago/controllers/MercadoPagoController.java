package com.renacer.renacer.app.payments.mercado_pago.controllers;

import java.util.HashMap;
import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.renacer.renacer.app.payments.mercado_pago.services.MercadoPagoService;

import lombok.AllArgsConstructor;

@RestController
@AllArgsConstructor
@RequestMapping("/api/payment/mp")
public class MercadoPagoController {
    private final MercadoPagoService mercadoPagoService;

    @PostMapping("/preference")
    public ResponseEntity<Map<String, String>> postMethodName() {
        try {
            String preferenceId = mercadoPagoService.createPreference();
            Map<String, String> response = new HashMap<>();
            response.put("preferenceId", preferenceId);
            return new ResponseEntity<>(response, HttpStatus.OK);
        } catch (Exception e) {
            Map<String, String> errorResponse = new HashMap<>();
            errorResponse.put("error", "Error al generar la instancia");
            return new ResponseEntity<>(errorResponse, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

}
