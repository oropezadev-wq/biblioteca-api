package com.universidad.biblioteca.client;

import com.universidad.biblioteca.config.AppProperties;
import com.universidad.biblioteca.exception.ServicioExternoException;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

import java.math.BigDecimal;
import java.time.Duration;
import java.util.Map;

/**
 * Consulta el tipo de cambio del dólar en una API externa gratuita (app.tipo-cambio.url) con RestTemplate.
 * La respuesta trae un campo "rates" con pares moneda y valor; se toma el de app.tipo-cambio.moneda (PEN).
 */
@Component
public class TipoCambioCliente {

    private final RestTemplate restTemplate;
    private final AppProperties.TipoCambio config;

    public TipoCambioCliente(AppProperties props) {
        this.config = props.tipoCambio();
        // Sin límite de tiempo, una API caída dejaría la petición colgada
        Duration limite = Duration.ofSeconds(config.timeoutSegundos());
        SimpleClientHttpRequestFactory fabrica = new SimpleClientHttpRequestFactory();
        fabrica.setConnectTimeout(limite);
        fabrica.setReadTimeout(limite);
        this.restTemplate = new RestTemplate(fabrica);
    }

    /** Cuántos soles vale un dólar hoy. Si la API no responde o responde mal, lanza ServicioExternoException (503). */
    public BigDecimal solesPorDolar() {
        Map<?, ?> respuesta;
        try {
            respuesta = restTemplate.getForObject(config.url(), Map.class);
        } catch (RuntimeException e) {
            // API caída, demora mayor al límite o URL mal escrita en application.properties
            throw new ServicioExternoException("No se pudo consultar el tipo de cambio");
        }
        if (respuesta == null || !(respuesta.get("rates") instanceof Map<?, ?> tasas)
                || !(tasas.get(config.moneda()) instanceof Number valor)) {
            throw new ServicioExternoException("La API de tipo de cambio no trajo el valor de " + config.moneda());
        }
        return new BigDecimal(valor.toString());
    }

    public String getMoneda() { return config.moneda(); }
}
