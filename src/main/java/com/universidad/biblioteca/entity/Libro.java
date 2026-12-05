package com.universidad.biblioteca.entity;

import jakarta.persistence.*;
import lombok.*;

import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "libros")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class Libro {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String titulo;

    @Column(nullable = false)
    private String autor;

    @Column(nullable = false, unique = true, length = 20)
    private String isbn;

    private String categoria;

    private Integer anioPublicacion;

    @Column(nullable = false)
    private Integer ejemplaresTotales;

    @Column(nullable = false)
    private Integer ejemplaresDisponibles;

    // Uno a muchos: un libro puede estar en muchos préstamos
    @OneToMany(mappedBy = "libro")
    @Builder.Default
    private List<Prestamo> prestamos = new ArrayList<>();
}
