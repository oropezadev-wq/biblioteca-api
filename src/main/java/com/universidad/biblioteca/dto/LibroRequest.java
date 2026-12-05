package com.universidad.biblioteca.dto;

import jakarta.validation.constraints.*;

/** Datos para crear o editar un libro (solo ADMIN). */
public record LibroRequest(
        @NotBlank(message = "El título es obligatorio") String titulo,
        @NotBlank(message = "El autor es obligatorio") String autor,
        @NotBlank(message = "El ISBN es obligatorio") @Size(max = 20) String isbn,
        String categoria,
        @Min(value = 1000, message = "Año inválido") @Max(value = 2100, message = "Año inválido") Integer anioPublicacion,
        @NotNull(message = "Los ejemplares son obligatorios") @Min(value = 1, message = "Debe haber al menos 1 ejemplar") Integer ejemplaresTotales) {}
