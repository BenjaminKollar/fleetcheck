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
@AutoConfigureMockMvc // No desactivamos filtros aquí porque queremos probar que el login SÍ es público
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
                .andExpect(status().isOk()) // 200 OK
                .andExpect(jsonPath("$.token").exists()); // Verifica que devuelva un token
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
                .andExpect(status().isForbidden()); // 403 Forbidden
    }
}