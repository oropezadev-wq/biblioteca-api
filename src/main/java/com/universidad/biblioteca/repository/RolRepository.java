package com.universidad.biblioteca.repository;

import com.universidad.biblioteca.entity.Rol;
import com.universidad.biblioteca.entity.RolNombre;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

/** Acceso a la tabla roles. */
public interface RolRepository extends JpaRepository<Rol, Long> {
    Optional<Rol> findByNombre(RolNombre nombre);
}
