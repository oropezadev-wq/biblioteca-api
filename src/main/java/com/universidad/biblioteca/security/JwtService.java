package com.universidad.biblioteca.security;

import com.universidad.biblioteca.config.AppProperties;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.util.Date;

/**
 * Crea y lee los tokens JWT firmados con la clave de app.jwt.secret.
 * Hay dos tipos, marcados con el claim "tipo":
 * - access: dura poco (app.jwt.expiration-minutes) y es el que se envía en cada petición.
 * - refresh: dura más (app.jwt.refresh-expiration-minutes) y solo sirve en /api/auth/refresh
 *   para pedir tokens nuevos sin volver a escribir la contraseña.
 */
@Service
public class JwtService {

    public static final String TIPO_ACCESS = "access";
    public static final String TIPO_REFRESH = "refresh";

    private final SecretKey key;
    private final long expirationMinutes;
    private final long refreshExpirationMinutes;

    public JwtService(AppProperties props) {
        this.key = Keys.hmacShaKeyFor(Decoders.BASE64.decode(props.jwt().secret()));
        this.expirationMinutes = props.jwt().expirationMinutes();
        this.refreshExpirationMinutes = props.jwt().refreshExpirationMinutes();
    }

    /** Token para usar la API: lleva el correo (subject) y los roles. */
    public String generarAccessToken(UserDetails user) {
        return Jwts.builder()
                .subject(user.getUsername())
                .claim("tipo", TIPO_ACCESS)
                .claim("roles", user.getAuthorities().stream().map(GrantedAuthority::getAuthority).toList())
                .issuedAt(new Date())
                .expiration(vence(expirationMinutes))
                .signWith(key)
                .compact();
    }

    /** Token para renovar la sesión: solo lleva el correo. */
    public String generarRefreshToken(UserDetails user) {
        return Jwts.builder()
                .subject(user.getUsername())
                .claim("tipo", TIPO_REFRESH)
                .issuedAt(new Date())
                .expiration(vence(refreshExpirationMinutes))
                .signWith(key)
                .compact();
    }

    /**
     * Lee el token y devuelve sus datos. Si la firma no coincide o ya venció,
     * lanza JwtException (quien lo llama decide responder 401).
     */
    public Claims leer(String token) {
        return Jwts.parser().verifyWith(key).build().parseSignedClaims(token).getPayload();
    }

    public boolean esDelTipo(Claims claims, String tipo) {
        return tipo.equals(claims.get("tipo", String.class));
    }

    public long getExpirationMinutes() { return expirationMinutes; }

    private Date vence(long minutos) {
        return new Date(System.currentTimeMillis() + minutos * 60_000);
    }
}
