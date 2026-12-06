package com.universidad.biblioteca.service;

import com.universidad.biblioteca.dto.*;
import com.universidad.biblioteca.entity.*;
import com.universidad.biblioteca.exception.ConflictException;
import com.universidad.biblioteca.exception.ResourceNotFoundException;
import com.universidad.biblioteca.repository.PrestamoRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

/**
 * Reglas de préstamos y devoluciones:
 * - Solo se presta si el usuario está activo, hay ejemplares y no tiene ya ese libro prestado.
 * - Prestar descuenta un ejemplar disponible; devolver lo repone.
 */
@Service
@RequiredArgsConstructor
public class PrestamoService {

    private static final int DIAS_POR_DEFECTO = 14;

    private final PrestamoRepository prestamoRepository;
    private final LibroService libroService;
    private final UsuarioService usuarioService;

    static PrestamoResponse toResponse(Prestamo p) {
        return new PrestamoResponse(p.getId(), p.getLibro().getId(), p.getLibro().getTitulo(),
                p.getUsuario().getId(), p.getUsuario().getNombre(),
                p.getFechaPrestamo(), p.getFechaLimite(), p.getFechaDevolucion(), p.getEstado());
    }

    @Transactional
    public PrestamoResponse registrar(PrestamoRequest req) {
        Usuario usuario = usuarioService.buscar(req.usuarioId());
        if (!usuario.isActivo()) {
            throw new ConflictException("El usuario está inactivo y no puede realizar préstamos");
        }
        // Con el libro bloqueado, otro préstamo del mismo libro espera a que este termine
        Libro libro = libroService.buscarParaActualizar(req.libroId());
        if (libro.getEjemplaresDisponibles() <= 0) {
            throw new ConflictException("No hay ejemplares disponibles de '" + libro.getTitulo() + "'");
        }
        if (prestamoRepository.existsByLibroIdAndUsuarioIdAndEstado(libro.getId(), usuario.getId(), EstadoPrestamo.ACTIVO)) {
            throw new ConflictException("El usuario ya tiene un préstamo activo de este libro");
        }
        int dias = req.diasPrestamo() != null ? req.diasPrestamo() : DIAS_POR_DEFECTO;
        libro.setEjemplaresDisponibles(libro.getEjemplaresDisponibles() - 1);

        Prestamo p = Prestamo.builder()
                .libro(libro).usuario(usuario)
                .fechaPrestamo(LocalDate.now())
                .fechaLimite(LocalDate.now().plusDays(dias))
                .estado(EstadoPrestamo.ACTIVO).build();
        return toResponse(prestamoRepository.save(p));
    }

    @Transactional
    public PrestamoResponse devolver(Long id) {
        Prestamo p = prestamoRepository.buscarParaActualizar(id)
                .orElseThrow(() -> new ResourceNotFoundException("Préstamo no encontrado con id " + id));
        if (p.getEstado() == EstadoPrestamo.DEVUELTO) {
            throw new ConflictException("El préstamo ya fue devuelto el " + p.getFechaDevolucion());
        }
        p.setEstado(EstadoPrestamo.DEVUELTO);
        p.setFechaDevolucion(LocalDate.now());
        // Se bloquea también el libro: dos devoluciones de préstamos distintos del mismo libro suman bien
        Libro libro = libroService.buscarParaActualizar(p.getLibro().getId());
        libro.setEjemplaresDisponibles(libro.getEjemplaresDisponibles() + 1);
        return toResponse(prestamoRepository.save(p));
    }

    @Transactional(readOnly = true)
    public List<PrestamoResponse> listarTodos(EstadoPrestamo estado) {
        List<Prestamo> lista = estado == null
                ? prestamoRepository.listarConDetalle()
                : prestamoRepository.listarPorEstado(estado);
        return lista.stream().map(PrestamoService::toResponse).toList();
    }

    /** Préstamos activos que ya pasaron su fecha límite (para avisar al usuario). */
    @Transactional(readOnly = true)
    public List<PrestamoResponse> vencidos() {
        return prestamoRepository.buscarVencidos(EstadoPrestamo.ACTIVO, LocalDate.now())
                .stream().map(PrestamoService::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public List<PrestamoResponse> historialDeUsuario(Long usuarioId) {
        usuarioService.buscar(usuarioId);
        return prestamoRepository.historialDeUsuario(usuarioId)
                .stream().map(PrestamoService::toResponse).toList();
    }
}
