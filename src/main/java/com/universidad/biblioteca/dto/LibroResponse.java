package com.universidad.biblioteca.dto;

/** Libro tal como lo ve el cliente, con los ejemplares que quedan disponibles. */
public record LibroResponse(Long id, String titulo, String autor, String isbn, String categoria,
                            Integer anioPublicacion, Integer ejemplaresTotales, Integer ejemplaresDisponibles) {}
