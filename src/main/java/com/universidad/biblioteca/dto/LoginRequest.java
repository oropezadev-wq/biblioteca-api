package com.universidad.biblioteca.dto;

import jakarta.validation.constraints.*;

/** Correo y contraseña para iniciar sesión. */
public record LoginRequest(
        @NotBlank(message = "El email es obligatorio") @Email String email,
        @NotBlank(message = "La contraseña es obligatoria") String password) {}
