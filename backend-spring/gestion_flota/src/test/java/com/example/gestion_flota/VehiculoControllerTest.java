package com.example.gestion_flota;

import com.example.gestion_flota.controller.VehiculoController;
import com.example.gestion_flota.entity.Vehiculo;
import com.example.gestion_flota.service.VehiculoService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest; // <-- RUTA CORREGIDA
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import com.example.gestion_flota.security.JwtService;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.test.context.support.WithMockUser;

import java.util.Collections;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(
        value = VehiculoController.class,
        properties = "app.init-data.enabled=false"
)
@WithMockUser
public class VehiculoControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private JwtService jwtService;

    @MockitoBean
    private UserDetailsService userDetailsService;

    @MockitoBean
    private VehiculoService vehiculoService;

    @Test
    public void testListarVehiculos() throws Exception {
        when(vehiculoService.obtenerTodos()).thenReturn(Collections.emptyList());

        mockMvc.perform(get("/api/vehiculos"))
                .andExpect(status().isOk());
    }

    @Test
    public void testCrearVehiculo() throws Exception {
        Vehiculo vehiculo = new Vehiculo();
        vehiculo.setPatente("ABCD12");

        when(vehiculoService.registrarVehiculo(any(Vehiculo.class))).thenReturn(vehiculo);

        mockMvc.perform(post("/api/vehiculos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"patente\":\"ABCD12\", \"tipo\":\"Camion\", \"responsable\":\"Juan\"}"))
                .andExpect(status().isCreated());
    }
}