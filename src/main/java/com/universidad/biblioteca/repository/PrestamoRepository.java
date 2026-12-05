package com.universidad.biblioteca.repository;

import com.universidad.biblioteca.entity.EstadoPrestamo;
import com.universidad.biblioteca.entity.Prestamo;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface PrestamoRepository extends JpaRepository<Prestamo, Long> {
    List<Prestamo> findByUsuarioIdOrderByFechaPrestamoDesc(Long usuarioId);
    List<Prestamo> findByEstado(EstadoPrestamo estado);
    boolean existsByLibroIdAndUsuarioIdAndEstado(Long libroId, Long usuarioId, EstadoPrestamo estado);
    boolean existsByLibroId(Long libroId);
}
