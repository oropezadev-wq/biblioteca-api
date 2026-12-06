package com.universidad.biblioteca.exception;

/** Un servicio externo (la API de tipo de cambio) no respondió o respondió mal (responde 503). */
public class ServicioExternoException extends RuntimeException {
    public ServicioExternoException(String message) { super(message); }
}
