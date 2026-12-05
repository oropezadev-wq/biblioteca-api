package com.universidad.biblioteca.service;

import com.universidad.biblioteca.dto.*;
import com.universidad.biblioteca.entity.RolNombre;
import com.universidad.biblioteca.entity.Usuario;
import com.universidad.biblioteca.repository.UsuarioRepository;
import com.universidad.biblioteca.security.JwtService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.stereotype.Service;

import java.util.Set;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UsuarioService usuarioService;
    private final UsuarioRepository usuarioRepository;
    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;

    /** El registro público siempre crea usuarios con rol USUARIO. */
    public AuthResponse register(RegisterRequest req) {
        Usuario u = usuarioService.crear(req.nombre(), req.email(), req.password(), Set.of(RolNombre.ROLE_USUARIO));
        return respuesta(u);
    }

    public AuthResponse login(LoginRequest req) {
        String correo = UsuarioService.normalizarEmail(req.email());
        // Si la contraseña no coincide, authenticate lanza BadCredentialsException (401)
        authenticationManager.authenticate(new UsernamePasswordAuthenticationToken(correo, req.password()));
        Usuario u = usuarioRepository.findByEmail(correo).orElseThrow();
        return respuesta(u);
    }

    private AuthResponse respuesta(Usuario u) {
        return new AuthResponse(jwtService.generarToken(u), "Bearer", jwtService.getExpirationMinutes(), UsuarioService.toResponse(u));
    }
}
