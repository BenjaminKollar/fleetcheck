package com.example.gestion_flota.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.client.RestClient;

import java.io.IOException;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.header;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.jsonPath;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.method;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withException;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withStatus;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess;

// Pruebas del cliente de Resend contra un servidor FALSO: no sale a internet ni usa claves reales.
class ResendEnviadorCorreoTest {

    private MockRestServiceServer servidor;
    private ResendEnviadorCorreo enviador;

    @BeforeEach
    void conectarAlServidorFalso() {
        RestClient.Builder constructor = ResendEnviadorCorreo.constructorDeCliente("clave-de-prueba");
        servidor = MockRestServiceServer.bindTo(constructor).build();
        enviador = new ResendEnviadorCorreo(constructor.build(), "onboarding@resend.dev");
    }

    @Test
    void enviar_armaLaPeticionCorrectaParaResend() {
        servidor.expect(requestTo("https://api.resend.com/emails"))
                .andExpect(method(HttpMethod.POST))
                .andExpect(header("Authorization", "Bearer clave-de-prueba"))
                .andExpect(jsonPath("$.from").value("onboarding@resend.dev"))
                .andExpect(jsonPath("$.to[0]").value("ana@empresa.cl"))
                .andExpect(jsonPath("$.subject").value("Asunto de prueba"))
                .andExpect(jsonPath("$.text").value("Mensaje de prueba"))
                .andRespond(withSuccess("{\"id\":\"abc123\"}", MediaType.APPLICATION_JSON));

        enviador.enviar("ana@empresa.cl", "Asunto de prueba", "Mensaje de prueba");

        servidor.verify();
    }

    @Test
    void enviar_resendRechazaElEnvio_lanzaErrorConElCodigoYElMotivo() {
        servidor.expect(requestTo("https://api.resend.com/emails"))
                .andRespond(withStatus(HttpStatus.FORBIDDEN)
                        .contentType(MediaType.APPLICATION_JSON)
                        .body("{\"message\":\"You can only send testing emails to your own email address\"}"));

        IllegalStateException error = assertThrows(IllegalStateException.class,
                () -> enviador.enviar("otra@empresa.cl", "Asunto", "Mensaje"));

        assertTrue(error.getMessage().contains("403"));
        assertTrue(error.getMessage().contains("testing emails"));
    }

    @Test
    void enviar_sinConexion_lanzaErrorClaro() {
        servidor.expect(requestTo("https://api.resend.com/emails"))
                .andRespond(withException(new IOException("sin internet")));

        IllegalStateException error = assertThrows(IllegalStateException.class,
                () -> enviador.enviar("ana@empresa.cl", "Asunto", "Mensaje"));

        assertTrue(error.getMessage().contains("No se pudo contactar a Resend"));
    }

    @Test
    void constructorDeCliente_sinClave_lanzaErrorQueExplicaQueFalta() {
        IllegalStateException error = assertThrows(IllegalStateException.class,
                () -> ResendEnviadorCorreo.constructorDeCliente("  "));

        assertTrue(error.getMessage().contains("RESEND_API_KEY"));
    }
}