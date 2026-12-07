package com.universidad.biblioteca.dto;

import jakarta.validation.constraints.*;

/** Datos para registrarse desde /api/auth/register (la cuenta nace con rol USUARIO). */
public record RegisterRequest(
        @NotBlank(message = "El nombre es obligatorio") @Size(max = 100) String nombre,
        @NotBlank(message = "El email es obligatorio") @Email(message = "Email inválido") String email,
        @NotBlank(message = "La contraseña es obligatoria") @Size(min = 8, max = 72, message = "La contraseña debe tener entre 8 y 72 caracteres") String password) {}
