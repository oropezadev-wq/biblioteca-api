package com.universidad.biblioteca.service;

import com.universidad.biblioteca.dto.*;
import com.universidad.biblioteca.entity.Libro;
import com.universidad.biblioteca.exception.ConflictException;
import com.universidad.biblioteca.exception.ResourceNotFoundException;
import com.universidad.biblioteca.repository.LibroRepository;
import com.universidad.biblioteca.repository.PrestamoRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Reglas del catálogo: ISBN único y no quitar ejemplares que están prestados. */
@Service
@RequiredArgsConstructor
public class LibroService {

    private final LibroRepository libroRepository;
    private final PrestamoRepository prestamoRepository;

    static LibroResponse toResponse(Libro l) {
        return new LibroResponse(l.getId(), l.getTitulo(), l.getAutor(), l.getIsbn(), l.getCategoria(),
                l.getAnioPublicacion(), l.getEjemplaresTotales(), l.getEjemplaresDisponibles());
    }

    @Transactional(readOnly = true)
    public Page<LibroResponse> listar(String q, Pageable pageable) {
        Page<Libro> page = (q == null || q.isBlank())
                ? libroRepository.findAll(pageable)
                : libroRepository.findByTituloContainingIgnoreCaseOrAutorContainingIgnoreCase(q, q, pageable);
        return page.map(LibroService::toResponse);
    }

    @Transactional(readOnly = true)
    public LibroResponse obtener(Long id) {
        return toResponse(buscar(id));
    }

    @Transactional
    public LibroResponse crear(LibroRequest r) {
        if (libroRepository.existsByIsbn(r.isbn())) {
            throw new ConflictException("Ya existe un libro con el ISBN " + r.isbn());
        }
        Libro l = Libro.builder().titulo(r.titulo()).autor(r.autor()).isbn(r.isbn())
                .categoria(r.categoria()).anioPublicacion(r.anioPublicacion())
                .ejemplaresTotales(r.ejemplaresTotales()).ejemplaresDisponibles(r.ejemplaresTotales()).build();
        return toResponse(libroRepository.save(l));
    }

    @Transactional
    public LibroResponse actualizar(Long id, LibroRequest r) {
        Libro l = buscar(id);
        if (!l.getIsbn().equals(r.isbn()) && libroRepository.existsByIsbn(r.isbn())) {
            throw new ConflictException("Ya existe un libro con el ISBN " + r.isbn());
        }
        int prestados = l.getEjemplaresTotales() - l.getEjemplaresDisponibles();
        if (r.ejemplaresTotales() < prestados) {
            throw new ConflictException("No se pueden tener menos ejemplares (" + r.ejemplaresTotales()
                    + ") que los actualmente prestados (" + prestados + ")");
        }
        l.setTitulo(r.titulo());
        l.setAutor(r.autor());
        l.setIsbn(r.isbn());
        l.setCategoria(r.categoria());
        l.setAnioPublicacion(r.anioPublicacion());
        l.setEjemplaresTotales(r.ejemplaresTotales());
        l.setEjemplaresDisponibles(r.ejemplaresTotales() - prestados);
        return toResponse(libroRepository.save(l));
    }

    @Transactional
    public void eliminar(Long id) {
        Libro l = buscar(id);
        if (l.getEjemplaresDisponibles() < l.getEjemplaresTotales()) {
            throw new ConflictException("No se puede eliminar: hay ejemplares prestados");
        }
        if (prestamoRepository.existsByLibroId(id)) {
            // Borrarlo dejaría préstamos sin libro: se conserva para no perder el historial
            throw new ConflictException("No se puede eliminar: el libro tiene préstamos en el historial");
        }
        libroRepository.delete(l);
        libroRepository.flush();
    }

    /** Igual que buscar, pero bloquea la fila del libro hasta que termine la transacción (ver LibroRepository). */
    public Libro buscarParaActualizar(Long id) {
        return libroRepository.buscarParaActualizar(id)
                .orElseThrow(() -> new ResourceNotFoundException("Libro no encontrado con id " + id));
    }

    public Libro buscar(Long id) {
        return libroRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Libro no encontrado con id " + id));
    }
}
