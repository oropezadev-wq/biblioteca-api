package com.universidad.biblioteca.dto;

import com.universidad.biblioteca.entity.Libro;
import jakarta.validation.constraints.*;

/** Datos para crear o editar un libro (solo ADMIN). */
public record LibroRequest(
        @NotBlank(message = "El título es obligatorio") @Size(max = 200, message = "El título admite hasta 200 caracteres") String titulo,
        @NotBlank(message = "El autor es obligatorio") @Size(max = 150, message = "El autor admite hasta 150 caracteres") String autor,
        @NotBlank(message = "El ISBN es obligatorio") @Size(max = 20)
        @Pattern(regexp = Libro.PATRON_ISBN, message = "ISBN inválido: 10 o 13 dígitos, con guiones opcionales (ej. 978-0132350884)")
        String isbn,
        @Size(max = 80, message = "La categoría admite hasta 80 caracteres") String categoria,
        @Min(value = 1000, message = "Año inválido") @Max(value = 2100, message = "Año inválido") Integer anioPublicacion,
        @NotNull(message = "Los ejemplares son obligatorios") @Min(value = 1, message = "Debe haber al menos 1 ejemplar") Integer ejemplaresTotales) {}
