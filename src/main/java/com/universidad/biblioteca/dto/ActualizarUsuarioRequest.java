package com.universidad.biblioteca.dto;

import jakarta.validation.constraints.*;

import java.util.Set;

/** Datos con los que el ADMIN edita un usuario. La contraseña es opcional: si no se envía, se mantiene. */
public record ActualizarUsuarioRequest(
        @NotBlank @Size(max = 100) String nombre,
        @NotBlank @Email @Size(max = 120) String email,
        @Size(min = 8, message = "La contraseña debe tener al menos 8 caracteres") String password,
        @NotEmpty(message = "Debe indicar al menos un rol (ROLE_ADMIN o ROLE_USUARIO)") Set<String> roles) {}
