package com.universidad.biblioteca.dto;

import com.universidad.biblioteca.entity.EstadoPrestamo;
import jakarta.validation.constraints.*;

import java.time.LocalDate;
import java.util.Set;

public final class Dtos {
    private Dtos() {}

    // ---------- Auth ----------
    public record RegisterRequest(
            @NotBlank(message = "El nombre es obligatorio") @Size(max = 100) String nombre,
            @NotBlank(message = "El email es obligatorio") @Email(message = "Email inválido") String email,
            @NotBlank(message = "La contraseña es obligatoria") @Size(min = 8, message = "La contraseña debe tener al menos 8 caracteres") String password) {}

    public record LoginRequest(
            @NotBlank(message = "El email es obligatorio") @Email String email,
            @NotBlank(message = "La contraseña es obligatoria") String password) {}

    public record AuthResponse(String token, String tipo, long expiraEnMs, UsuarioResponse usuario) {}

    // ---------- Usuario ----------
    public record UsuarioResponse(Long id, String nombre, String email, boolean activo, Set<String> roles) {}

    public record CrearUsuarioRequest(
            @NotBlank @Size(max = 100) String nombre,
            @NotBlank @Email String email,
            @NotBlank @Size(min = 8) String password,
            @NotEmpty(message = "Debe indicar al menos un rol (ROLE_ADMIN o ROLE_USUARIO)") Set<String> roles) {}

    // ---------- Libro ----------
    public record LibroRequest(
            @NotBlank(message = "El título es obligatorio") String titulo,
            @NotBlank(message = "El autor es obligatorio") String autor,
            @NotBlank(message = "El ISBN es obligatorio") @Size(max = 20) String isbn,
            String categoria,
            @Min(value = 1000, message = "Año inválido") @Max(value = 2100, message = "Año inválido") Integer anioPublicacion,
            @NotNull(message = "Los ejemplares son obligatorios") @Min(value = 1, message = "Debe haber al menos 1 ejemplar") Integer ejemplaresTotales) {}

    public record LibroResponse(Long id, String titulo, String autor, String isbn, String categoria,
                                Integer anioPublicacion, Integer ejemplaresTotales, Integer ejemplaresDisponibles) {}

    // ---------- Préstamo ----------
    public record PrestamoRequest(
            @NotNull(message = "usuarioId es obligatorio") Long usuarioId,
            @NotNull(message = "libroId es obligatorio") Long libroId,
            @Min(value = 1, message = "Mínimo 1 día") @Max(value = 60, message = "Máximo 60 días") Integer diasPrestamo) {}

    public record PrestamoResponse(Long id, Long libroId, String libroTitulo, Long usuarioId, String usuarioNombre,
                                   LocalDate fechaPrestamo, LocalDate fechaLimite, LocalDate fechaDevolucion,
                                   EstadoPrestamo estado) {}
}
