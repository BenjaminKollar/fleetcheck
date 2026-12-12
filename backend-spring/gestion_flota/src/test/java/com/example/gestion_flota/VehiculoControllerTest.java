package com.example.gestion_flota;

import com.example.gestion_flota.entity.Vehiculo;
import com.example.gestion_flota.repository.VehiculoRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc(addFilters = false) // ✅ DESACTIVAMOS LOS FILTROS DE SEGURIDAD
public class VehiculoControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private VehiculoRepository vehiculoRepository;

    @BeforeEach
    public void setUp() {
        // Limpiamos la tabla antes de cada prueba
        vehiculoRepository.deleteAll();
    }

    @Test
    public void testListarVehiculos() throws Exception {
        mockMvc.perform(get("/api/vehiculos"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray());
    }

    @Test
    public void testCrearVehiculo() throws Exception {
        String nuevoVehiculoJson = "{\"patente\":\"ABCD12\", \"tipo\":\"Camion\", \"responsable\":\"Juan\"}";

        mockMvc.perform(post("/api/vehiculos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(nuevoVehiculoJson))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.patente").value("ABCD12"));
    }
}