package com.universidad.biblioteca.controller;

import com.universidad.biblioteca.dto.*;
import com.universidad.biblioteca.entity.Usuario;
import com.universidad.biblioteca.service.UsuarioService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/** Perfil propio y gestión de cuentas (ADMIN). */
@RestController
@RequestMapping("/api/usuarios")
@RequiredArgsConstructor
@Tag(name = "Usuarios", description = "Gestión de cuentas de usuario")
public class UsuarioController {

    private final UsuarioService usuarioService;

    @Operation(summary = "Ver mi perfil (ADMIN y USUARIO)")
    @GetMapping("/me")
    public UsuarioResponse me(@AuthenticationPrincipal Usuario actual) {
        return UsuarioService.toResponse(actual);
    }

    @Operation(summary = "Listar usuarios (solo ADMIN)")
    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping
    public List<UsuarioResponse> listar() {
        return usuarioService.listar();
    }

    @Operation(summary = "Obtener usuario por id (solo ADMIN)")
    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping("/{id}")
    public UsuarioResponse obtener(@PathVariable Long id) {
        return usuarioService.obtener(id);
    }

    @Operation(summary = "Crear usuario con roles específicos (solo ADMIN)")
    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping
    public ResponseEntity<UsuarioResponse> crear(@Valid @RequestBody CrearUsuarioRequest req) {
        return ResponseEntity.status(HttpStatus.CREATED).body(usuarioService.crearComoAdmin(req));
    }

    @Operation(summary = "Activar o desactivar un usuario (solo ADMIN)")
    @PreAuthorize("hasRole('ADMIN')")
    @PatchMapping("/{id}/estado")
    public UsuarioResponse cambiarEstado(@PathVariable Long id, @RequestParam boolean activo) {
        return usuarioService.cambiarEstado(id, activo);
    }
}
