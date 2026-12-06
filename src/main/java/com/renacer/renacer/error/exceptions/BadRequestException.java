package com.renacer.renacer.error.exceptions;

/** Datos válidos en forma pero inconsistentes entre sí (p. ej. precio de oferta mayor al precio). */
public class BadRequestException extends RuntimeException {

    public BadRequestException(String message) {
        super(message);
    }
}
