package com.universidad.biblioteca.service;

import com.universidad.biblioteca.dto.*;
import com.universidad.biblioteca.entity.RolNombre;
import com.universidad.biblioteca.entity.Usuario;
import com.universidad.biblioteca.exception.TokenInvalidoException;
import com.universidad.biblioteca.mapper.UsuarioMapper;
import com.universidad.biblioteca.repository.UsuarioRepository;
import com.universidad.biblioteca.security.JwtService;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.stereotype.Service;

import java.util.Set;

/** Registro, login y refresco de tokens. */
@Service
@RequiredArgsConstructor
public class AuthService {

    private final UsuarioService usuarioService;
    private final UsuarioRepository usuarioRepository;
    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;
    private final UsuarioMapper usuarioMapper;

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

    /**
     * Canjea un refreshToken válido por un accessToken y un refreshToken nuevos.
     * Se rechaza si está vencido o alterado, si es un accessToken o si el usuario fue desactivado.
     */
    public AuthResponse refresh(RefreshRequest req) {
        Claims claims;
        try {
            claims = jwtService.leer(req.refreshToken());
        } catch (JwtException | IllegalArgumentException e) {
            throw new TokenInvalidoException("Refresh token inválido o expirado");
        }
        if (!jwtService.esDelTipo(claims, JwtService.TIPO_REFRESH)) {
            throw new TokenInvalidoException("El token enviado no es un refresh token");
        }
        Usuario u = usuarioRepository.findByEmail(claims.getSubject())
                .orElseThrow(() -> new TokenInvalidoException("Refresh token inválido o expirado"));
        if (!u.isActivo()) {
            throw new TokenInvalidoException("El usuario está inactivo");
        }
        return respuesta(u);
    }

    private AuthResponse respuesta(Usuario u) {
        return new AuthResponse(jwtService.generarAccessToken(u), jwtService.generarRefreshToken(u), "Bearer",
                jwtService.getExpirationMinutes(), usuarioMapper.toResponse(u));
    }
}
