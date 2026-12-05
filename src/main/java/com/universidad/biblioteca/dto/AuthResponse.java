package com.universidad.biblioteca.dto;

/** Respuesta del login y del registro: el token y los datos del usuario. */
public record AuthResponse(String token, String tipo, long expiraEnMinutos, UsuarioResponse usuario) {}
