package com.renacer.renacer.error.exceptions;

public class NotFoundException extends RuntimeException {

    public NotFoundException(String entity, String id) {
        super("The " + entity + " with id: " + id + " was not found.");

    }
}
