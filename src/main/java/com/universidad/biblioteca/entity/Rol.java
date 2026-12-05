package com.universidad.biblioteca.entity;

import jakarta.persistence.*;
import lombok.*;

/** Rol guardado en la tabla roles; se relaciona con usuarios mediante usuario_roles. */
@Entity
@Table(name = "roles")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class Rol {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, unique = true, length = 30)
    private RolNombre nombre;
}
