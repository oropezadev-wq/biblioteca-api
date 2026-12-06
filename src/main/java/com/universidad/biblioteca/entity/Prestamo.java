package com.universidad.biblioteca.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.NotNull;
import lombok.*;

import java.time.LocalDate;

/**
 * Préstamo de un libro a un usuario. Es la tabla que une Usuario y Libro (un muchos a muchos
 * con datos propios: fechas y estado), por eso se modela como entidad con dos relaciones @ManyToOne.
 */
@Entity
@Table(name = "prestamos")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class Prestamo {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // LAZY: el libro y el usuario se leen solo cuando se necesitan (o con join fetch en las consultas)
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "libro_id")
    private Libro libro;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "usuario_id")
    private Usuario usuario;

    @NotNull
    @Column(nullable = false)
    private LocalDate fechaPrestamo;

    @NotNull
    @Column(nullable = false)
    private LocalDate fechaLimite;

    private LocalDate fechaDevolucion;

    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private EstadoPrestamo estado;

    /** Regla entre dos campos: la fecha límite debe ser posterior a la fecha del préstamo. */
    @AssertTrue(message = "La fecha límite debe ser posterior a la fecha del préstamo")
    public boolean isFechaLimiteValida() {
        return fechaPrestamo == null || fechaLimite == null || fechaLimite.isAfter(fechaPrestamo);
    }
}
