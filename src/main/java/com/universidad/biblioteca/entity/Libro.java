package com.universidad.biblioteca.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.*;

import java.util.ArrayList;
import java.util.List;

/**
 * Libro del catálogo. Las anotaciones de validación se revisan otra vez antes de guardar,
 * aunque los datos ya vengan validados desde LibroRequest.
 */
@Entity
@Table(name = "libros")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class Libro {

    /** ISBN-10 (9 dígitos y un dígito o X) o ISBN-13 (13 dígitos); los guiones son opcionales. */
    public static final String PATRON_ISBN = "^(\\d-?){9}[\\dX]$|^(\\d-?){12}\\d$";

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank @Size(max = 200)
    @Column(nullable = false, length = 200)
    private String titulo;

    @NotBlank @Size(max = 150)
    @Column(nullable = false, length = 150)
    private String autor;

    @NotBlank @Pattern(regexp = PATRON_ISBN)
    @Column(nullable = false, unique = true, length = 20)
    private String isbn;

    @Size(max = 80)
    @Column(length = 80)
    private String categoria;

    private Integer anioPublicacion;

    @NotNull @Min(1)
    @Column(nullable = false)
    private Integer ejemplaresTotales;

    @NotNull @Min(0)
    @Column(nullable = false)
    private Integer ejemplaresDisponibles;

    // Uno a muchos: un libro puede estar en muchos préstamos
    @OneToMany(mappedBy = "libro")
    @Builder.Default
    private List<Prestamo> prestamos = new ArrayList<>();

    /** Regla entre dos campos: nunca puede haber más ejemplares disponibles que ejemplares en total. */
    @AssertTrue(message = "Los ejemplares disponibles no pueden superar a los totales")
    public boolean isDisponiblesValidos() {
        return ejemplaresTotales == null || ejemplaresDisponibles == null || ejemplaresDisponibles <= ejemplaresTotales;
    }
}
