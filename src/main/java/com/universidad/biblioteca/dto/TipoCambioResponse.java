package com.universidad.biblioteca.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/** Tipo de cambio del día: cuántas unidades de monedaDestino vale 1 unidad de monedaOrigen. */
public record TipoCambioResponse(String monedaOrigen, String monedaDestino, BigDecimal valor, LocalDateTime consultadoEn) {}
