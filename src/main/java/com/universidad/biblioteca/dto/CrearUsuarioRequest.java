package com.universidad.biblioteca.dto;

import jakarta.validation.constraints.*;

import java.util.Set;

/** Datos con los que el ADMIN crea un usuario eligiendo sus roles. */
public record CrearUsuarioRequest(
        @NotBlank @Size(max = 100) String nombre,
        @NotBlank @Email String email,
        @NotBlank @Size(min = 8) String password,
        @NotEmpty(message = "Debe indicar al menos un rol (ROLE_ADMIN o ROLE_USUARIO)") Set<String> roles) {}
