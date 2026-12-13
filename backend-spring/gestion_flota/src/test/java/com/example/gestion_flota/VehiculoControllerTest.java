package com.example.gestion_flota;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc(addFilters = false) // Desactivamos los filtros de seguridad
@Transactional // Al terminar cada prueba se deshace todo lo que guardó: no ensucia la base real
public class VehiculoControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    public void testListarVehiculos() throws Exception {
        mockMvc.perform(get("/api/vehiculos"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray());
    }

    @Test
    public void testCrearVehiculo() throws Exception {
        // Patente aleatoria: no choca con vehículos que ya existan en la base
        String patente = "T" + UUID.randomUUID().toString().substring(0, 5);
        String nuevoVehiculoJson = "{\"patente\":\"" + patente + "\", \"tipo\":\"Camion\", \"responsable\":\"Juan\"}";

        mockMvc.perform(post("/api/vehiculos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(nuevoVehiculoJson))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.patente").value(patente));
    }
}