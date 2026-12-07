package com.universidad.biblioteca.config;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.universidad.biblioteca.exception.ErrorResponse;
import com.universidad.biblioteca.security.JwtAuthenticationFilter;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

import java.io.IOException;

/**
 * Reglas de seguridad de la API.
 * - Sin sesión (STATELESS): cada petición trae su token JWT en el encabezado Authorization.
 * - Qué rol puede usar cada ruta se define aquí, en un solo lugar. Los controladores repiten la regla con
 *   @PreAuthorize (o @Secured) para que se vea junto a cada endpoint.
 * - 401 (sin token o token inválido) y 403 (rol insuficiente) responden con el mismo JSON que el resto de errores.
 */
@Configuration
@EnableMethodSecurity(securedEnabled = true) // activa @PreAuthorize y también @Secured
@RequiredArgsConstructor
public class SecurityConfig {

    private final JwtAuthenticationFilter jwtFilter;
    // El ObjectMapper de Spring ya sabe escribir fechas como texto ISO, igual que en las demás respuestas
    private final ObjectMapper objectMapper;

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http.csrf(AbstractHttpConfigurer::disable)
            // Usa el CorsConfigurationSource de CorsConfig
            .cors(Customizer.withDefaults())
            .sessionManagement(s -> s.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
            .authorizeHttpRequests(a -> a
                // Públicas. OPTIONS es el preflight que el navegador envía antes de llamar desde otro origen
                .requestMatchers(HttpMethod.OPTIONS, "/**").permitAll()
                .requestMatchers("/api/auth/**").permitAll()
                // "/" solo redirige a Swagger
                .requestMatchers(HttpMethod.GET, "/").permitAll()
                .requestMatchers("/swagger-ui.html", "/swagger-ui/**", "/v3/api-docs/**").permitAll()
                // /error es la ruta interna donde Spring arma la respuesta de un error; sin esto se vería un 401
                .requestMatchers("/error").permitAll()
                // Libros: todos los usuarios con sesión consultan; solo ADMIN agrega, edita o elimina
                .requestMatchers(HttpMethod.GET, "/api/libros/**").authenticated()
                .requestMatchers("/api/libros/**").hasRole("ADMIN")
                // Préstamos: cada usuario ve su historial; lo demás es del ADMIN
                .requestMatchers(HttpMethod.GET, "/api/prestamos/mis-prestamos").authenticated()
                .requestMatchers("/api/prestamos/**").hasRole("ADMIN")
                // Usuarios: cada uno ve su perfil; la gestión de cuentas es del ADMIN
                .requestMatchers(HttpMethod.GET, "/api/usuarios/me").authenticated()
                .requestMatchers("/api/usuarios/**").hasRole("ADMIN")
                .anyRequest().authenticated())
            .exceptionHandling(e -> e
                .authenticationEntryPoint((req, res, ex) ->
                        escribirError(res, 401, "Unauthorized", "Token ausente, inválido o expirado", req.getRequestURI()))
                .accessDeniedHandler((req, res, ex) ->
                        escribirError(res, 403, "Forbidden", "No tienes permisos para acceder a este recurso", req.getRequestURI())))
            // El filtro JWT corre antes del filtro de usuario y contraseña de Spring
            .addFilterBefore(jwtFilter, UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }

    private void escribirError(HttpServletResponse res, int status, String error, String mensaje, String ruta) throws IOException {
        res.setStatus(status);
        res.setContentType(MediaType.APPLICATION_JSON_VALUE);
        res.setCharacterEncoding("UTF-8");
        objectMapper.writeValue(res.getWriter(), ErrorResponse.of(status, error, mensaje, ruta, null));
    }
}
