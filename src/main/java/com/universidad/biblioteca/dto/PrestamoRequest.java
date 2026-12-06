package com.universidad.biblioteca.dto;

import jakarta.validation.constraints.*;

/** Datos para registrar un préstamo; si no se indican los días, son 14. */
public record PrestamoRequest(
        @NotNull(message = "usuarioId es obligatorio") Long usuarioId,
        @NotNull(message = "libroId es obligatorio") Long libroId,
        @Min(value = 1, message = "Mínimo 1 día") @Max(value = 60, message = "Máximo 60 días") Integer diasPrestamo) {}
