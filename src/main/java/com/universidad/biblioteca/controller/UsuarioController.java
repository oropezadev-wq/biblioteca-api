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
import org.springframework.security.access.annotation.Secured;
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
        return usuarioService.perfil(actual);
    }

    @Operation(summary = "Listar usuarios o buscarlos por nombre con ?nombre= (solo ADMIN)")
    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping
    public List<UsuarioResponse> listar(@RequestParam(required = false) String nombre) {
        return usuarioService.listar(nombre);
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
    public UsuarioResponse cambiarEstado(@PathVariable Long id, @RequestParam boolean activo,
                                         @AuthenticationPrincipal Usuario actual) {
        return usuarioService.cambiarEstado(id, activo, actual.getId());
    }

    @Operation(summary = "Editar un usuario (solo ADMIN)")
    @PreAuthorize("hasRole('ADMIN')")
    @PutMapping("/{id}")
    public UsuarioResponse actualizar(@PathVariable Long id, @Valid @RequestBody ActualizarUsuarioRequest req,
                                      @AuthenticationPrincipal Usuario actual) {
        return usuarioService.actualizar(id, req, actual.getId());
    }

    // @Secured hace lo mismo que @PreAuthorize("hasRole('ADMIN')"), pero solo acepta nombres de rol
    // (con el prefijo ROLE_); @PreAuthorize acepta expresiones, por ejemplo hasAnyRole o condiciones.
    @Operation(summary = "Eliminar un usuario sin préstamos (solo ADMIN)")
    @Secured("ROLE_ADMIN")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Long id, @AuthenticationPrincipal Usuario actual) {
        usuarioService.eliminar(id, actual.getId());
        return ResponseEntity.noContent().build();
    }
}
