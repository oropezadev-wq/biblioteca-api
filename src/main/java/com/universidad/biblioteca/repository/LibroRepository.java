package com.universidad.biblioteca.repository;

import com.universidad.biblioteca.entity.Libro;
import jakarta.persistence.LockModeType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

/** Acceso a la tabla libros. Spring Data genera las consultas a partir del nombre de cada método. */
public interface LibroRepository extends JpaRepository<Libro, Long> {
    boolean existsByIsbn(String isbn);
    Page<Libro> findByTituloContainingIgnoreCaseOrAutorContainingIgnoreCase(String titulo, String autor, Pageable pageable);

    /**
     * Lee el libro y bloquea su fila (SELECT ... FOR UPDATE) hasta que termine la transacción.
     * Si dos préstamos del último ejemplar llegan a la vez, el segundo espera y luego ve que ya no hay stock.
     */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select l from Libro l where l.id = :id")
    Optional<Libro> buscarParaActualizar(@Param("id") Long id);
}
