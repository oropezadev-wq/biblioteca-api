package com.universidad.biblioteca.dto;

import jakarta.validation.constraints.NotBlank;

/** Refresh token recibido en el login, para pedir tokens nuevos. */
public record RefreshRequest(
        @NotBlank(message = "El refreshToken es obligatorio") String refreshToken) {}
