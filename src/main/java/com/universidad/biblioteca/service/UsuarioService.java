package com.universidad.biblioteca.service;

import com.universidad.biblioteca.dto.*;
import com.universidad.biblioteca.entity.Rol;
import com.universidad.biblioteca.entity.RolNombre;
import com.universidad.biblioteca.entity.Usuario;
import com.universidad.biblioteca.exception.BadRequestException;
import com.universidad.biblioteca.exception.ConflictException;
import com.universidad.biblioteca.exception.ResourceNotFoundException;
import com.universidad.biblioteca.repository.RolRepository;
import com.universidad.biblioteca.repository.UsuarioRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

/** Creación y consulta de usuarios; convierte la entidad en UsuarioResponse para no exponer la contraseña. */
@Service
@RequiredArgsConstructor
public class UsuarioService {

    private final UsuarioRepository usuarioRepository;
    private final RolRepository rolRepository;
    private final PasswordEncoder passwordEncoder;

    public static UsuarioResponse toResponse(Usuario u) {
        return new UsuarioResponse(u.getId(), u.getNombre(), u.getEmail(), u.isActivo(),
                u.getRoles().stream().map(r -> r.getNombre().name()).collect(Collectors.toSet()));
    }

    /** Crea la cuenta con la contraseña cifrada. El correo se guarda en minúsculas para que no se repita. */
    @Transactional
    public Usuario crear(String nombre, String email, String password, Set<RolNombre> roles) {
        String correo = normalizarEmail(email);
        if (usuarioRepository.existsByEmail(correo)) {
            throw new ConflictException("Ya existe un usuario con el email " + correo);
        }
        Set<Rol> entidades = new HashSet<>();
        for (RolNombre n : roles) {
            entidades.add(rolRepository.findByNombre(n)
                    .orElseThrow(() -> new ResourceNotFoundException("Rol no encontrado: " + n)));
        }
        return usuarioRepository.save(Usuario.builder()
                .nombre(nombre).email(correo)
                .password(passwordEncoder.encode(password))
                .roles(entidades).build());
    }

    @Transactional
    public UsuarioResponse crearComoAdmin(CrearUsuarioRequest req) {
        Set<RolNombre> roles = new HashSet<>();
        for (String r : req.roles()) {
            try {
                roles.add(RolNombre.valueOf(r.toUpperCase()));
            } catch (IllegalArgumentException e) {
                throw new BadRequestException("Rol inválido: " + r + ". Use ROLE_ADMIN o ROLE_USUARIO");
            }
        }
        return toResponse(crear(req.nombre(), req.email(), req.password(), roles));
    }

    @Transactional(readOnly = true)
    public List<UsuarioResponse> listar() {
        return usuarioRepository.findAll().stream().map(UsuarioService::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public UsuarioResponse obtener(Long id) {
        return toResponse(buscar(id));
    }

    @Transactional
    public UsuarioResponse cambiarEstado(Long id, boolean activo) {
        Usuario u = buscar(id);
        u.setActivo(activo);
        return toResponse(usuarioRepository.save(u));
    }

    /** "Ana@Uni.edu " y "ana@uni.edu" son el mismo correo. */
    public static String normalizarEmail(String email) {
        return email.trim().toLowerCase();
    }

    public Usuario buscar(Long id) {
        return usuarioRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Usuario no encontrado con id " + id));
    }
}
