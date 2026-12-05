package com.universidad.biblioteca.config;

import com.universidad.biblioteca.entity.Rol;
import com.universidad.biblioteca.entity.RolNombre;
import com.universidad.biblioteca.entity.Usuario;
import com.universidad.biblioteca.repository.RolRepository;
import com.universidad.biblioteca.repository.UsuarioRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.util.Set;

@Slf4j
@Component
@RequiredArgsConstructor
public class DataInitializer implements CommandLineRunner {

    private final RolRepository rolRepository;
    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;

    @Value("${app.admin.email}") private String adminEmail;
    @Value("${app.admin.password}") private String adminPassword;

    @Override
    public void run(String... args) {
        for (RolNombre n : RolNombre.values()) {
            if (rolRepository.findByNombre(n).isEmpty()) {
                rolRepository.save(Rol.builder().nombre(n).build());
            }
        }
        if (!usuarioRepository.existsByEmail(adminEmail)) {
            Rol admin = rolRepository.findByNombre(RolNombre.ROLE_ADMIN).orElseThrow();
            usuarioRepository.save(Usuario.builder()
                    .nombre("Administrador")
                    .email(adminEmail)
                    .password(passwordEncoder.encode(adminPassword))
                    .roles(Set.of(admin))
                    .build());
            log.info("Usuario ADMIN inicial creado: {}", adminEmail);
        }
    }
}
