package com.universidad.biblioteca.repository;

import com.universidad.biblioteca.entity.EstadoPrestamo;
import com.universidad.biblioteca.entity.Prestamo;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

/**
 * Las consultas con "join fetch" traen el préstamo junto con su libro y su usuario en un solo SELECT.
 * Sin eso, Hibernate haría una consulta extra por cada préstamo para leer el título y el nombre (problema N+1).
 */
public interface PrestamoRepository extends JpaRepository<Prestamo, Long> {

    boolean existsByLibroIdAndUsuarioIdAndEstado(Long libroId, Long usuarioId, EstadoPrestamo estado);
    boolean existsByLibroId(Long libroId);
    boolean existsByUsuarioId(Long usuarioId);

    @Query("select p from Prestamo p join fetch p.libro join fetch p.usuario order by p.fechaPrestamo desc, p.id desc")
    List<Prestamo> listarConDetalle();

    @Query("select p from Prestamo p join fetch p.libro join fetch p.usuario "
            + "where p.estado = :estado order by p.fechaPrestamo desc, p.id desc")
    List<Prestamo> listarPorEstado(@Param("estado") EstadoPrestamo estado);

    @Query("select p from Prestamo p join fetch p.libro join fetch p.usuario "
            + "where p.usuario.id = :usuarioId order by p.fechaPrestamo desc, p.id desc")
    List<Prestamo> historialDeUsuario(@Param("usuarioId") Long usuarioId);

    /** Préstamos activos cuya fecha límite ya pasó, del más atrasado al menos atrasado. */
    @Query("select p from Prestamo p join fetch p.libro join fetch p.usuario "
            + "where p.estado = :estado and p.fechaLimite < :hoy order by p.fechaLimite")
    List<Prestamo> buscarVencidos(@Param("estado") EstadoPrestamo estado, @Param("hoy") LocalDate hoy);

    /** Lee el préstamo y bloquea su fila: dos devoluciones del mismo préstamo a la vez no suman dos ejemplares. */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select p from Prestamo p where p.id = :id")
    Optional<Prestamo> buscarParaActualizar(@Param("id") Long id);
}
