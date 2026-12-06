package com.universidad.biblioteca.config;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

import java.util.List;

/**
 * Propiedades propias de la aplicación, leídas de application.properties con el prefijo {@code app}.
 * Por ejemplo, {@code app.jwt.expiration-minutes} llega a {@code jwt().expirationMinutes()}.
 * Si falta un valor obligatorio o no es válido, la aplicación no arranca y dice cuál es.
 */
@Validated
@ConfigurationProperties(prefix = "app")
public record AppProperties(
        @Valid @NotNull Jwt jwt,
        @Valid @NotNull Cors cors,
        @Valid @NotNull Admin admin,
        @Valid @NotNull TipoCambio tipoCambio
) {

    /** API externa de tipo de cambio: dirección, moneda que se lee y segundos máximos de espera. */
    public record TipoCambio(
            @NotBlank String url,
            @NotBlank String moneda,
            @Positive int timeoutSegundos
    ) {
    }

    /** Clave en Base64 para firmar los tokens y cuántos minutos dura cada tipo de token. */
    public record Jwt(
            @NotBlank String secret,
            @Positive long expirationMinutes,
            @Positive long refreshExpirationMinutes
    ) {
    }

    /** Orígenes (frontends) que pueden llamar a la API desde el navegador. */
    public record Cors(@NotEmpty List<String> allowedOrigins) {
    }

    /** Cuenta ADMIN que se crea al primer arranque si no existe. */
    public record Admin(
            @NotBlank @Email String email,
            @NotBlank String password
    ) {
    }
}
