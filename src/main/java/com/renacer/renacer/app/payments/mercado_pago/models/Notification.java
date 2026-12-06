package com.renacer.renacer.app.payments.mercado_pago.models;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Cuerpo del webhook de Mercado Pago. Solo se usan el tipo y el id del recurso;
 * el resto de los campos se ignora.
 */
@Data
@NoArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)
public class Notification {

    private String type;
    private String action;
    private Resource data;

    @Data
    @NoArgsConstructor
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class Resource {
        private String id;
    }
}
