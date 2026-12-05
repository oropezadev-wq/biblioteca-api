package com.universidad.biblioteca.exception;

/** La operación choca con el estado actual de los datos (responde 409). */
public class ConflictException extends RuntimeException {
    public ConflictException(String message) { super(message); }
}
