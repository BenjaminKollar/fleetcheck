package com.example.gestion_flota.controller;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
public class AuthControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    public void testLoginExitoso() throws Exception {
        String loginJson = "{"
                + "\"email\":\"admin@fleetcheck.com\","
                + "\"password\":\"123456\""
                + "}";

        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(loginJson))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.token").exists());
    }

    @Test
    public void testLoginFallido() throws Exception {
        String loginJson = "{"
                + "\"email\":\"admin@fleetcheck.com\","
                + "\"password\":\"clave_incorrecta\""
                + "}";

        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(loginJson))
                .andExpect(status().isUnauthorized());
    }

    @Test
    public void testRecuperarPasswordExitoso() throws Exception {
        String requestJson = "{\"email\":\"admin@fleetcheck.com\"}";

        mockMvc.perform(post("/api/auth/recuperar-password")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestJson))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.mensaje").value("Se ha enviado un enlace de recuperación a: admin@fleetcheck.com"));
    }

    @Test
    public void testRecuperarPasswordCorreoVacio() throws Exception {
        String requestJson = "{\"email\":\"\"}";

        mockMvc.perform(post("/api/auth/recuperar-password")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestJson))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("El correo es obligatorio"));
    }
}