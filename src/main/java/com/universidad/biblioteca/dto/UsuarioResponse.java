package com.universidad.biblioteca.dto;

import java.util.Set;

/** Datos públicos de un usuario (nunca se devuelve la contraseña). */
public record UsuarioResponse(Long id, String nombre, String email, boolean activo, Set<String> roles) {}
