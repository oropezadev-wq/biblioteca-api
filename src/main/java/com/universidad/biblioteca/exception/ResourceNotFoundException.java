package com.universidad.biblioteca.exception;

/** El recurso pedido no existe (responde 404). */
public class ResourceNotFoundException extends RuntimeException {
    public ResourceNotFoundException(String message) { super(message); }
}
