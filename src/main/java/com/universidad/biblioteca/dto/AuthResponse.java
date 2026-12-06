package com.universidad.biblioteca.dto;

/**
 * Respuesta del login, del registro y del refresco: el accessToken para usar la API,
 * el refreshToken para renovarlo y los datos del usuario.
 */
public record AuthResponse(String accessToken, String refreshToken, String tipo, long expiraEnMinutos,
                           UsuarioResponse usuario) {}
