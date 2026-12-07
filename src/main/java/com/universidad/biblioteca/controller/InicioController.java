package com.universidad.biblioteca.controller;

import io.swagger.v3.oas.annotations.Hidden;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

/** Al abrir http://localhost:8080/ en el navegador se muestra la documentación (Swagger) en vez de un 401. */
@Controller
@Hidden // no aparece en Swagger: no es un endpoint de la API
public class InicioController {

    @GetMapping("/")
    public String inicio() {
        return "redirect:/swagger-ui.html";
    }
}
