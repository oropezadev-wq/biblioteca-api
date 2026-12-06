package com.universidad.biblioteca.controller;

import com.universidad.biblioteca.client.TipoCambioCliente;
import com.universidad.biblioteca.dto.TipoCambioResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDateTime;

/** Consumo de una API externa: tipo de cambio del dólar (ADMIN y USUARIO). */
@RestController
@RequestMapping("/api/tipo-cambio")
@RequiredArgsConstructor
@Tag(name = "Tipo de cambio", description = "Consulta a una API externa")
public class TipoCambioController {

    private final TipoCambioCliente tipoCambioCliente;

    @Operation(summary = "Tipo de cambio del día de USD a PEN (503 si la API externa no responde)")
    @GetMapping
    public TipoCambioResponse consultar() {
        return new TipoCambioResponse("USD", tipoCambioCliente.getMoneda(), tipoCambioCliente.solesPorDolar(), LocalDateTime.now());
    }
}
