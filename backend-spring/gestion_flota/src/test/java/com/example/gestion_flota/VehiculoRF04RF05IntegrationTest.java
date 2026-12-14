package com.example.gestion_flota;

import com.example.gestion_flota.controller.VehiculoController;
import com.example.gestion_flota.entity.Vehiculo;
import com.example.gestion_flota.repository.VehiculoRepository;
import com.example.gestion_flota.service.PlanificadorAlertas;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.transaction.annotation.Transactional;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest(properties = {
        "spring.datasource.url=jdbc:h2:mem:vehiculos_rf0405_test;MODE=PostgreSQL",
        "spring.datasource.driver-class-name=org.h2.Driver",
        "spring.datasource.username=sa",
        "spring.datasource.password=",
        "spring.jpa.hibernate.ddl-auto=create-drop",
        "spring.jpa.database-platform=org.hibernate.dialect.H2Dialect",
        "spring.jpa.properties.hibernate.dialect=org.hibernate.dialect.H2Dialect",
        "alertas.cron=-"
})
@Transactional
class VehiculoRF04RF05IntegrationTest {

    @Autowired
    private VehiculoController controller;

    @Autowired
    private VehiculoRepository repository;

    @MockitoBean
    private PlanificadorAlertas planificadorAlertas;

    private MockMvc mockMvc;

    @BeforeEach
    void configurar() {
        mockMvc = MockMvcBuilders
                .standaloneSetup(controller)
                .build();
    }

    private Vehiculo crearVehiculo(String patente) {

        Vehiculo vehiculo = new Vehiculo();

        vehiculo.setPatente(patente);
        vehiculo.setTipo("Camioneta");
        vehiculo.setResponsable("Pablo");

        return repository.save(vehiculo);
    }

    @Test
    void registrarVehiculoCorrectamente() throws Exception {

        mockMvc.perform(post("/api/vehiculos")
                        .contentType("application/json")
                        .content("""
                                {
                                    "patente": "TEST01",
                                    "tipo": "Camioneta",
                                    "responsable": "Pablo"
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.patente").value("TEST01"))
                .andExpect(jsonPath("$.id").isNumber());

        assertTrue(repository.existsByPatente("TEST01"));
    }

    @Test
    void rechazarPatenteDuplicada() throws Exception {

        crearVehiculo("TEST02");

        mockMvc.perform(post("/api/vehiculos")
                        .contentType("application/json")
                        .content("""
                                {
                                    "patente": "TEST02",
                                    "tipo": "Camioneta",
                                    "responsable": "Pablo"
                                }
                                """))
                .andExpect(status().isConflict());

        assertEquals(1L, repository.count());
    }

    @Test
    void rechazarVehiculoSinPatente() throws Exception {

        mockMvc.perform(post("/api/vehiculos")
                        .contentType("application/json")
                        .content("""
                                {
                                    "tipo": "Camioneta",
                                    "responsable": "Pablo"
                                }
                                """))
                .andExpect(status().isBadRequest());

        assertEquals(0L, repository.count());
    }

    @Test
    void consultarDetalleDeVehiculo() throws Exception {

        Vehiculo vehiculo = crearVehiculo("TEST03");

        mockMvc.perform(get("/api/vehiculos/{id}",
                        vehiculo.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.patente").value("TEST03"))
                .andExpect(jsonPath("$.tipo").value("Camioneta"))
                .andExpect(jsonPath("$.responsable").value("Pablo"));
    }

    @Test
    void consultarVehiculoInexistente() throws Exception {

        mockMvc.perform(get("/api/vehiculos/999999"))
                .andExpect(status().isNotFound());
    }

    @Test
    void modificarVehiculoCorrectamente() throws Exception {

        Vehiculo vehiculo = crearVehiculo("TEST04");

        mockMvc.perform(put("/api/vehiculos/{id}",
                        vehiculo.getId())
                        .contentType("application/json")
                        .content("""
                                {
                                    "patente": "TEST04",
                                    "tipo": "Camion",
                                    "responsable": "Alonso"
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.tipo").value("Camion"))
                .andExpect(jsonPath("$.responsable").value("Alonso"));

        Vehiculo actualizado = repository
                .findById(vehiculo.getId())
                .orElseThrow();

        assertEquals("Camion", actualizado.getTipo());
        assertEquals("Alonso", actualizado.getResponsable());
    }

    @Test
    void rechazarPatenteDuplicadaAlModificar() throws Exception {

        Vehiculo vehiculo = crearVehiculo("TEST05");

        crearVehiculo("TEST06");

        mockMvc.perform(put("/api/vehiculos/{id}",
                        vehiculo.getId())
                        .contentType("application/json")
                        .content("""
                                {
                                    "patente": "TEST06",
                                    "tipo": "Camioneta",
                                    "responsable": "Pablo"
                                }
                                """))
                .andExpect(status().isConflict());

        assertEquals("TEST05", repository
                .findById(vehiculo.getId())
                .orElseThrow()
                .getPatente());
    }
}