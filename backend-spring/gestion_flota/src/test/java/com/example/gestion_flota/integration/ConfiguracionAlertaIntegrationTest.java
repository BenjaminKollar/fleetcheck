package com.example.gestion_flota.integration;

import com.example.gestion_flota.entity.ConfiguracionAlerta;
import com.example.gestion_flota.entity.Vehiculo;
import com.example.gestion_flota.repository.ConfiguracionAlertaRepository;
import com.example.gestion_flota.repository.VehiculoRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithAnonymousUser;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.transaction.annotation.Transactional;
import org.junit.jupiter.api.BeforeEach;
import org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;

import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

// PRUEBAS DE INTEGRACIÓN - Caso de uso: Configurar Alertas de Vehículo.
// A diferencia de las unitarias, aquí NADA está simulado: la petición pasa por la seguridad,
// el controlador, el servicio, el repositorio y la base de datos (AHORA ESTA USANDO H2 EN MEMORIA, NO POSTGRESQL)
// Las pruebas de integración usan H2 en memoria para ser reproducibles sin instalar nada; la aplicación real usa PostgreSQL.
//
// @Transactional: al terminar cada prueba se hace "rollback", es decir, todo lo que la
// prueba guardó se deshace. Así tus datos reales de desarrollo quedan intactos.
// @WithMockUser: simula a un usuario con sesión iniciada (el login tiene sus propias pruebas).
@SpringBootTest(properties = "app.init-data.enabled=false")
@Transactional
@WithMockUser
class ConfiguracionAlertaIntegrationTest {

    @Autowired
    private WebApplicationContext context;

    private MockMvc mockMvc;

    // Armamos el MockMvc a mano para conectarle la seguridad de pruebas: sin esto,
    // el usuario simulado de @WithMockUser nunca llega a la petición.
    @BeforeEach
    void prepararMockMvc() {
        mockMvc = MockMvcBuilders
                .webAppContextSetup(context)
                .apply(SecurityMockMvcConfigurers.springSecurity())
                .build();
    }

    @Autowired
    private VehiculoRepository vehiculoRepository;

    @Autowired
    private ConfiguracionAlertaRepository configuracionAlertaRepository;

    // Crea un vehículo real en la BD (se deshace solo al terminar la prueba).
    // La patente lleva un trozo aleatorio para no chocar con vehículos existentes.
    private Vehiculo crearVehiculoDePrueba() {
        Vehiculo vehiculo = new Vehiculo();
        vehiculo.setPatente("IT" + UUID.randomUUID().toString().substring(0, 6));
        vehiculo.setTipo("Camion");
        return vehiculoRepository.save(vehiculo);
    }

    // Manda POST /api/alertas igual que lo haría el frontend
    private ResultActions programarAlerta(String correo, int diasAntes, Long vehiculoId) throws Exception {
        String json = """
                {"correo": "%s", "diasAntes": %d, "vehiculo": {"id": %d}}
                """.formatted(correo, diasAntes, vehiculoId);

        return mockMvc.perform(post("/api/alertas")
                .contentType(MediaType.APPLICATION_JSON)
                .content(json));
    }

    @Test
    void programarAlerta_datosValidos_respondeCreatedYQuedaGuardadaEnLaBD() throws Exception {
        Vehiculo vehiculo = crearVehiculoDePrueba();

        programarAlerta("  Ana@Empresa.CL ", 7, vehiculo.getId())
                .andExpect(status().isCreated());

        // No basta con que responda 201: verificamos que de verdad quedó en la base de datos
        List<ConfiguracionAlerta> guardadas = configuracionAlertaRepository.findByVehiculoId(vehiculo.getId());
        assertEquals(1, guardadas.size());
        assertEquals("ana@empresa.cl", guardadas.get(0).getCorreo());
        assertEquals(7, guardadas.get(0).getDiasAntes());
    }

    @Test
    void programarAlerta_variasAnticipacionesParaElMismoCorreo_guardaTodas() throws Exception {
        Vehiculo vehiculo = crearVehiculoDePrueba();

        programarAlerta("ana@empresa.cl", 7, vehiculo.getId()).andExpect(status().isCreated());
        programarAlerta("ana@empresa.cl", 1, vehiculo.getId()).andExpect(status().isCreated());

        assertEquals(2, configuracionAlertaRepository.findByVehiculoId(vehiculo.getId()).size());
    }

    @Test
    void programarAlerta_alertaDuplicada_respondeConflictYNoDuplica() throws Exception {
        Vehiculo vehiculo = crearVehiculoDePrueba();

        programarAlerta("ana@empresa.cl", 7, vehiculo.getId()).andExpect(status().isCreated());
        programarAlerta("ana@empresa.cl", 7, vehiculo.getId()).andExpect(status().isConflict());

        assertEquals(1, configuracionAlertaRepository.findByVehiculoId(vehiculo.getId()).size());
    }

    @Test
    void programarAlerta_correoInvalido_respondeBadRequestYNoGuarda() throws Exception {
        Vehiculo vehiculo = crearVehiculoDePrueba();

        programarAlerta("ana-empresa.cl", 7, vehiculo.getId()).andExpect(status().isBadRequest());

        assertTrue(configuracionAlertaRepository.findByVehiculoId(vehiculo.getId()).isEmpty());
    }

    @Test
    void programarAlerta_sinDiasAntes_respondeBadRequestYNoGuarda() throws Exception {
        Vehiculo vehiculo = crearVehiculoDePrueba();
        String json = """
                {"correo": "ana@empresa.cl", "vehiculo": {"id": %d}}
                """.formatted(vehiculo.getId());

        mockMvc.perform(post("/api/alertas")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isBadRequest());

        assertTrue(configuracionAlertaRepository.findByVehiculoId(vehiculo.getId()).isEmpty());
    }

    @Test
    void programarAlerta_vehiculoInexistente_respondeBadRequest() throws Exception {
        programarAlerta("ana@empresa.cl", 7, 999_999_999L).andExpect(status().isBadRequest());
    }

    @Test
    void verAlertas_devuelveLasProgramadasDelVehiculo() throws Exception {
        Vehiculo vehiculo = crearVehiculoDePrueba();
        programarAlerta("ana@empresa.cl", 7, vehiculo.getId()).andExpect(status().isCreated());

        String respuesta = mockMvc.perform(get("/api/alertas/vehiculo/" + vehiculo.getId()))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();

        assertTrue(respuesta.contains("ana@empresa.cl"));
    }

    @Test
    void quitarAlerta_existente_respondeNoContentYSeBorraDeLaBD() throws Exception {
        Vehiculo vehiculo = crearVehiculoDePrueba();
        programarAlerta("ana@empresa.cl", 7, vehiculo.getId()).andExpect(status().isCreated());
        Long alertaId = configuracionAlertaRepository.findByVehiculoId(vehiculo.getId()).get(0).getId();

        mockMvc.perform(delete("/api/alertas/" + alertaId)).andExpect(status().isNoContent());

        assertTrue(configuracionAlertaRepository.findById(alertaId).isEmpty());
    }

    // @WithAnonymousUser anula el @WithMockUser de la clase: aquí NO hay sesión.
    // Verifica que SecurityConfig sigue activa y protege el endpoint. Aceptamos cualquier 4xx
    // (401 o 403) porque lo importante es que la petición sea rechazada.
    @Test
    @WithAnonymousUser
    void sinSesion_rechazaLaPeticion() throws Exception {
        mockMvc.perform(get("/api/alertas/vehiculo/1")).andExpect(status().is4xxClientError());
    }
}