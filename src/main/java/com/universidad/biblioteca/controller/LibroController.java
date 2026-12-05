package com.universidad.biblioteca.controller;

import com.universidad.biblioteca.dto.*;
import com.universidad.biblioteca.service.LibroService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

/** Catálogo de libros: todos consultan; solo ADMIN agrega, edita o elimina. */
@RestController
@RequestMapping("/api/libros")
@RequiredArgsConstructor
@Tag(name = "Libros", description = "Catálogo de libros")
public class LibroController {

    private final LibroService libroService;

    @Operation(summary = "Consultar catálogo (ADMIN y USUARIO). Filtro opcional ?q= por título o autor")
    @GetMapping
    public Page<LibroResponse> listar(@RequestParam(required = false) String q,
                                      @PageableDefault(size = 10, sort = "titulo") Pageable pageable) {
        return libroService.listar(q, pageable);
    }

    @Operation(summary = "Consultar un libro por id (ADMIN y USUARIO)")
    @GetMapping("/{id}")
    public LibroResponse obtener(@PathVariable Long id) {
        return libroService.obtener(id);
    }

    @Operation(summary = "Agregar libro (solo ADMIN)")
    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping
    public ResponseEntity<LibroResponse> crear(@Valid @RequestBody LibroRequest req) {
        return ResponseEntity.status(HttpStatus.CREATED).body(libroService.crear(req));
    }

    @Operation(summary = "Actualizar libro (solo ADMIN)")
    @PreAuthorize("hasRole('ADMIN')")
    @PutMapping("/{id}")
    public LibroResponse actualizar(@PathVariable Long id, @Valid @RequestBody LibroRequest req) {
        return libroService.actualizar(id, req);
    }

    @Operation(summary = "Eliminar libro (solo ADMIN)")
    @PreAuthorize("hasRole('ADMIN')")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        libroService.eliminar(id);
        return ResponseEntity.noContent().build();
    }
}
