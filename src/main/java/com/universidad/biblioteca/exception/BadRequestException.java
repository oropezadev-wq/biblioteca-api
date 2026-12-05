package com.universidad.biblioteca.exception;

/** Datos que el cliente envió mal y que no se detectan con las anotaciones de validación (responde 400). */
public class BadRequestException extends RuntimeException {
    public BadRequestException(String message) { super(message); }
}
