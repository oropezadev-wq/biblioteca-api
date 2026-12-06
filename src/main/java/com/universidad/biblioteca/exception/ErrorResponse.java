package com.universidad.biblioteca.exception;

import java.time.LocalDateTime;
import java.util.Map;

/** Formato único de todas las respuestas de error. */
public record ErrorResponse(LocalDateTime timestamp, int status, String error, String mensaje,
                            String ruta, Map<String, String> detalles) {
    public static ErrorResponse of(int status, String error, String mensaje, String ruta, Map<String, String> detalles) {
        return new ErrorResponse(LocalDateTime.now(), status, error, mensaje, ruta, detalles);
    }
}
