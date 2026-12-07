package com.universidad.biblioteca.dto;

import jakarta.validation.constraints.*;

import java.util.Set;

/** Datos con los que el ADMIN crea un usuario eligiendo sus roles. */
public record CrearUsuarioRequest(
        @NotBlank @Size(max = 100) String nombre,
        @NotBlank @Email String email,
        @NotBlank @Size(min = 8, max = 72, message = "La contraseña debe tener entre 8 y 72 caracteres") String password,
        @NotEmpty(message = "Debe indicar al menos un rol (ROLE_ADMIN o ROLE_USUARIO)")
        Set<@NotBlank(message = "El rol no puede estar vacío") String> roles) {}
