package com.universidad.biblioteca.repository;

import com.universidad.biblioteca.entity.Usuario;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

/** Acceso a la tabla usuarios; el correo se busca ya en minúsculas. */
public interface UsuarioRepository extends JpaRepository<Usuario, Long> {
    Optional<Usuario> findByEmail(String email);
    boolean existsByEmail(String email);
    // Para editar: el correo no puede ser de OTRO usuario
    boolean existsByEmailAndIdNot(String email, Long id);
    // Búsqueda por nombre: "ana" encuentra "Ana Pérez"
    List<Usuario> findByNombreContainingIgnoreCaseOrderByNombre(String nombre);
}
