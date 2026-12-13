package com.example.gestion_flota.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.client.JdkClientHttpRequestFactory;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestClientResponseException;

import java.net.http.HttpClient;
import java.time.Duration;
import java.util.List;
import java.util.Map;

// Versión REAL del enchufe de correo: manda el mensaje a través de la API de Resend.
// Solo se activa si  alertas.correo.proveedor=resend  (por defecto se usa CorreoEnConsola).
@Service
@ConditionalOnProperty(name = "alertas.correo.proveedor", havingValue = "resend")
public class ResendEnviadorCorreo implements EnviadorCorreo {

    private static final String URL_BASE = "https://api.resend.com";

    private final RestClient restClient;
    private final String remitente;

    // Constructor que usa Spring: toma la clave y el remitente de la configuración.
    @Autowired
    public ResendEnviadorCorreo(@Value("${resend.api-key}") String apiKey,
                                @Value("${resend.remitente}") String remitente) {
        this(constructorDeCliente(apiKey).requestFactory(conTiempoLimite()).build(), remitente);
    }

    // Constructor para pruebas: recibe un cliente ya armado (apuntando a un servidor falso).
    public ResendEnviadorCorreo(RestClient restClient, String remitente) {
        this.restClient = restClient;
        this.remitente = remitente;
    }

    // Arma el cliente HTTP con la dirección de Resend y la clave. Está separado para que
    // las pruebas puedan reutilizarlo y conectarlo a un servidor falso.
    public static RestClient.Builder constructorDeCliente(String apiKey) {
        if (apiKey == null || apiKey.isBlank()) {
            throw new IllegalStateException(
                    "Falta la clave de Resend: agrega RESEND_API_KEY=... en el archivo .env");
        }
        return RestClient.builder()
                .baseUrl(URL_BASE)
                .defaultHeader(HttpHeaders.AUTHORIZATION, "Bearer " + apiKey);
    }

    // Sin tiempos límite, si Resend no responde la revisión diaria podría quedar esperando para siempre.
    private static JdkClientHttpRequestFactory conTiempoLimite() {
        HttpClient httpClient = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(5)).build();
        JdkClientHttpRequestFactory fabrica = new JdkClientHttpRequestFactory(httpClient);
        fabrica.setReadTimeout(Duration.ofSeconds(10));
        return fabrica;
    }

    @Override
    public void enviar(String destinatario, String asunto, String mensaje) {
        Map<String, Object> cuerpo = Map.of(
                "from", remitente,
                "to", List.of(destinatario),
                "subject", asunto,
                "text", mensaje);
        try {
            restClient.post()
                    .uri("/emails")
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(cuerpo)
                    .retrieve()
                    .toBodilessEntity();
        } catch (RestClientResponseException e) {
            // Resend respondió con un error (por ejemplo 403 si el destinatario no está permitido)
            throw new IllegalStateException("Resend rechazó el envío (HTTP " + e.getStatusCode().value()
                    + "): " + e.getResponseBodyAsString(), e);
        } catch (RestClientException e) {
            // No hubo respuesta: sin internet, tiempo agotado, etc.
            throw new IllegalStateException("No se pudo contactar a Resend: " + e.getMessage(), e);
        }
    }
}