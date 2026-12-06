package com.universidad.biblioteca;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;

/** Punto de entrada de la API: arranca Spring Boot con el servidor en el puerto 8080. */
@SpringBootApplication
@ConfigurationPropertiesScan // registra AppProperties (y cualquier otro record con @ConfigurationProperties)
public class BibliotecaApplication {
    public static void main(String[] args) {
        SpringApplication.run(BibliotecaApplication.class, args);
    }
}
