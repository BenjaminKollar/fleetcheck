package com.example.gestion_flota.integration;

import com.example.gestion_flota.entity.Vehiculo;
import com.example.gestion_flota.repository.VehiculoRepository;
import com.example.gestion_flota.repository.VencimientoRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.context.WebApplicationContext;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

// PRUEBAS DE INTEGRACIÓN - Registrar y consultar vencimientos (parte de Configurar Alertas).
// La petición recorre seguridad, controlador, servicio, repositorio y base de datos H2.
// @Transactional deshace lo guardado al terminar cada prueba.
// @WithMockUser simula un usuario con sesión iniciada.
@SpringBootTest(properties = "app.init-data.enabled=false")
@Transactional
@WithMockUser
class VencimientoIntegrationTest {

    @Autowired
    private WebApplicationContext context;

    @Autowired
    private VehiculoRepository vehiculoRepository;

    @Autowired
    private VencimientoRepository vencimientoRepository;

    private MockMvc mockMvc;
    private Vehiculo vehiculo;

    // Se ejecuta antes de CADA prueba: prepara el "navegador falso" y un vehículo
    @BeforeEach
    void preparar() {
        mockMvc = MockMvcBuilders
                .webAppContextSetup(context)
                .apply(SecurityMockMvcConfigurers.springSecurity())
                .build();

        Vehiculo nuevo = new Vehiculo();
        nuevo.setPatente("IT" + UUID.randomUUID().toString().substring(0, 6));
        nuevo.setTipo("Camion");
        vehiculo = vehiculoRepository.save(nuevo);
    }

    // Manda POST /api/vencimientos con el JSON indicado
    private ResultActions registrar(String json) throws Exception {
        return mockMvc.perform(post("/api/vencimientos")
                .contentType(MediaType.APPLICATION_JSON)
                .content(json));
    }

    // Caso feliz
    @Test
    void registrar_datosValidos_respondeCreatedYQuedaGuardado() throws Exception {
        String json = """
                {"tipo": "REVISION_TECNICA", "fechaVencimiento": "2027-03-15", "vehiculo": {"id": %d}}
                """.formatted(vehiculo.getId());

        registrar(json).andExpect(status().isCreated());

        assertEquals(1, vencimientoRepository.findByVehiculoId(vehiculo.getId()).size());
    }

    // Caso de error
    @Test
    void registrar_sinFecha_respondeBadRequestYNoGuarda() throws Exception {
        String json = """
                {"tipo": "REVISION_TECNICA", "vehiculo": {"id": %d}}
                """.formatted(vehiculo.getId());

        registrar(json).andExpect(status().isBadRequest());

        assertTrue(vencimientoRepository.findByVehiculoId(vehiculo.getId()).isEmpty());
    }

    // Las dos consultas: por vehículo y todos
    @Test
    void listar_despuesDeRegistrar_devuelveElVencimiento() throws Exception {
        String json = """
                {"tipo": "MANTENCION", "fechaVencimiento": "2027-03-15", "vehiculo": {"id": %d}}
                """.formatted(vehiculo.getId());
        registrar(json).andExpect(status().isCreated());

        String delVehiculo = mockMvc.perform(get("/api/vencimientos/vehiculo/" + vehiculo.getId()))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
        assertTrue(delVehiculo.contains("MANTENCION"));

        mockMvc.perform(get("/api/vencimientos")).andExpect(status().isOk());
    }
}