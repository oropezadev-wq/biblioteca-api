package com.universidad.biblioteca.controller;

import com.universidad.biblioteca.dto.*;
import com.universidad.biblioteca.entity.EstadoPrestamo;
import com.universidad.biblioteca.entity.Usuario;
import com.universidad.biblioteca.service.PrestamoService;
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

/** Préstamos y devoluciones (ADMIN) e historial propio (cualquier usuario con sesión). */
@RestController
@RequestMapping("/api/prestamos")
@RequiredArgsConstructor
@Tag(name = "Préstamos", description = "Registro de préstamos, devoluciones e historial")
public class PrestamoController {

    private final PrestamoService prestamoService;

    @Operation(summary = "Registrar préstamo (solo ADMIN)")
    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping
    public ResponseEntity<PrestamoResponse> registrar(@Valid @RequestBody PrestamoRequest req) {
        return ResponseEntity.status(HttpStatus.CREATED).body(prestamoService.registrar(req));
    }

    @Operation(summary = "Registrar devolución (solo ADMIN)")
    @PreAuthorize("hasRole('ADMIN')")
    @PutMapping("/{id}/devolucion")
    public PrestamoResponse devolver(@PathVariable Long id) {
        return prestamoService.devolver(id);
    }

    @Operation(summary = "Listar todos los préstamos, filtro opcional ?estado=ACTIVO|DEVUELTO (solo ADMIN)")
    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping
    public List<PrestamoResponse> listar(@RequestParam(required = false) EstadoPrestamo estado) {
        return prestamoService.listarTodos(estado);
    }

    @Operation(summary = "Préstamos activos con la fecha límite vencida (solo ADMIN)")
    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping("/vencidos")
    public List<PrestamoResponse> vencidos() {
        return prestamoService.vencidos();
    }

    @Operation(summary = "Historial de préstamos de un usuario (solo ADMIN)")
    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping("/usuario/{usuarioId}")
    public List<PrestamoResponse> historialUsuario(@PathVariable Long usuarioId) {
        return prestamoService.historialDeUsuario(usuarioId);
    }

    @Operation(summary = "Consultar mi propio historial de préstamos (USUARIO y ADMIN)")
    @GetMapping("/mis-prestamos")
    public List<PrestamoResponse> misPrestamos(@AuthenticationPrincipal Usuario actual) {
        return prestamoService.historialDeUsuario(actual.getId());
    }
}
