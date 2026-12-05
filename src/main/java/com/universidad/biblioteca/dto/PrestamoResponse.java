package com.universidad.biblioteca.dto;

import com.universidad.biblioteca.entity.EstadoPrestamo;

import java.time.LocalDate;

/** Préstamo con el título del libro y el nombre del usuario. */
public record PrestamoResponse(Long id, Long libroId, String libroTitulo, Long usuarioId, String usuarioNombre,
                               LocalDate fechaPrestamo, LocalDate fechaLimite, LocalDate fechaDevolucion,
                               EstadoPrestamo estado) {}
