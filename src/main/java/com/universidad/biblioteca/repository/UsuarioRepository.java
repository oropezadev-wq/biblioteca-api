package com.universidad.biblioteca.repository;

import com.universidad.biblioteca.entity.Usuario;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

/** Acceso a la tabla usuarios; el correo se busca ya en minúsculas. */
public interface UsuarioRepository extends JpaRepository<Usuario, Long> {
    Optional<Usuario> findByEmail(String email);
    boolean existsByEmail(String email);
    // Para editar: el correo no puede ser de OTRO usuario
    boolean existsByEmailAndIdNot(String email, Long id);
    // Consulta SQL NATIVA (nativeQuery = true): se escribe en SQL de PostgreSQL con el nombre real
    // de la tabla, no en JPQL. Va en el repositorio; el servicio solo la llama.
    // Búsqueda por nombre: "ana" encuentra "Ana Pérez"
    @Query(value = "SELECT * FROM usuarios WHERE LOWER(nombre) LIKE LOWER(CONCAT('%', :nombre, '%')) ORDER BY nombre",
            nativeQuery = true)
    List<Usuario> buscarPorNombre(@Param("nombre") String nombre);
}
