package com.universidad.biblioteca.service;

import com.universidad.biblioteca.dto.*;
import com.universidad.biblioteca.entity.Rol;
import com.universidad.biblioteca.entity.RolNombre;
import com.universidad.biblioteca.entity.Usuario;
import com.universidad.biblioteca.exception.BadRequestException;
import com.universidad.biblioteca.exception.ConflictException;
import com.universidad.biblioteca.exception.ResourceNotFoundException;
import com.universidad.biblioteca.mapper.UsuarioMapper;
import com.universidad.biblioteca.repository.PrestamoRepository;
import com.universidad.biblioteca.repository.RolRepository;
import com.universidad.biblioteca.repository.UsuarioRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Sort;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

/** Creación, consulta, edición y eliminación de usuarios; convierte la entidad en UsuarioResponse para no exponer la contraseña. */
@Service
@RequiredArgsConstructor
public class UsuarioService {

    private final UsuarioRepository usuarioRepository;
    private final RolRepository rolRepository;
    private final PrestamoRepository prestamoRepository;
    private final PasswordEncoder passwordEncoder;
    private final UsuarioMapper usuarioMapper;


    /** Crea la cuenta con la contraseña cifrada. El correo se guarda en minúsculas para que no se repita. */
    @Transactional
    public Usuario crear(String nombre, String email, String password, Set<RolNombre> roles) {
        String correo = normalizarEmail(email);
        if (usuarioRepository.existsByEmail(correo)) {
            throw new ConflictException("Ya existe un usuario con el email " + correo);
        }
        return usuarioRepository.save(Usuario.builder()
                .nombre(nombre).email(correo)
                .password(passwordEncoder.encode(password))
                .roles(buscarRoles(roles)).build());
    }

    @Transactional
    public UsuarioResponse crearComoAdmin(CrearUsuarioRequest req) {
        return usuarioMapper.toResponse(crear(req.nombre(), req.email(), req.password(), convertirRoles(req.roles())));
    }

    /** Lista todos los usuarios o, si llega un nombre, solo los que lo contienen. */
    @Transactional(readOnly = true)
    public List<UsuarioResponse> listar(String nombre) {
        List<Usuario> usuarios = (nombre == null || nombre.isBlank())
                ? usuarioRepository.findAll(Sort.by("nombre"))
                : usuarioRepository.buscarPorNombre(nombre.trim());
        return usuarioMapper.toResponseList(usuarios);
    }

    /** Perfil del usuario que inició sesión (GET /api/usuarios/me). */
    public UsuarioResponse perfil(Usuario actual) {
        return usuarioMapper.toResponse(actual);
    }

    /** Edita nombre, correo, roles y, si se envía, la contraseña. */
    @Transactional
    public UsuarioResponse actualizar(Long id, ActualizarUsuarioRequest req, Long idActual) {
        Usuario u = buscar(id);
        Set<RolNombre> roles = convertirRoles(req.roles());
        // Si el ADMIN se quitara su propio rol, la API podría quedarse sin administrador
        if (id.equals(idActual) && !roles.contains(RolNombre.ROLE_ADMIN)) {
            throw new ConflictException("No puede quitarse su propio rol ADMIN");
        }
        String correo = normalizarEmail(req.email());
        if (usuarioRepository.existsByEmailAndIdNot(correo, id)) {
            throw new ConflictException("Ya existe otro usuario con el email " + correo);
        }
        u.setNombre(req.nombre().trim());
        u.setEmail(correo);
        u.setRoles(buscarRoles(roles));
        if (req.password() != null) {
            u.setPassword(passwordEncoder.encode(req.password()));
        }
        return usuarioMapper.toResponse(usuarioRepository.save(u));
    }

    /**
     * Borra un usuario sin préstamos. Si tiene historial se conserva (se puede desactivar)
     * y el ADMIN no puede borrar su propia cuenta.
     */
    @Transactional
    public void eliminar(Long id, Long idActual) {
        Usuario u = buscar(id);
        if (u.getId().equals(idActual)) {
            throw new ConflictException("No puede eliminar su propia cuenta");
        }
        if (prestamoRepository.existsByUsuarioId(id)) {
            throw new ConflictException("No se puede eliminar: el usuario tiene préstamos en el historial. Desactívelo");
        }
        usuarioRepository.delete(u);
        usuarioRepository.flush();
    }

    @Transactional(readOnly = true)
    public UsuarioResponse obtener(Long id) {
        return usuarioMapper.toResponse(buscar(id));
    }

    @Transactional
    public UsuarioResponse cambiarEstado(Long id, boolean activo, Long idActual) {
        Usuario u = buscar(id);
        if (!activo && id.equals(idActual)) {
            throw new ConflictException("No puede desactivar su propia cuenta");
        }
        u.setActivo(activo);
        return usuarioMapper.toResponse(usuarioRepository.save(u));
    }

    /** "Ana@Uni.edu " y "ana@uni.edu" son el mismo correo. */
    public static String normalizarEmail(String email) {
        return email.trim().toLowerCase();
    }

    /** Convierte "ROLE_ADMIN" o "role_usuario" en el enum; otro texto responde 400. */
    private Set<RolNombre> convertirRoles(Set<String> textos) {
        Set<RolNombre> roles = new HashSet<>();
        for (String r : textos) {
            try {
                roles.add(RolNombre.valueOf(r.trim().toUpperCase()));
            } catch (IllegalArgumentException e) {
                throw new BadRequestException("Rol inválido: " + r + ". Use ROLE_ADMIN o ROLE_USUARIO");
            }
        }
        return roles;
    }

    private Set<Rol> buscarRoles(Set<RolNombre> roles) {
        Set<Rol> entidades = new HashSet<>();
        for (RolNombre n : roles) {
            entidades.add(rolRepository.findByNombre(n)
                    .orElseThrow(() -> new ResourceNotFoundException("Rol no encontrado: " + n)));
        }
        return entidades;
    }

    public Usuario buscar(Long id) {
        return usuarioRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Usuario no encontrado con id " + id));
    }
}
