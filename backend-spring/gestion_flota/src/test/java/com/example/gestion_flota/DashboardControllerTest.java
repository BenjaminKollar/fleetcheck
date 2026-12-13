package com.example.gestion_flota;

import com.example.gestion_flota.controller.DashboardController;
import com.example.gestion_flota.dto.DashboardDTO;
import com.example.gestion_flota.service.DashboardService;

import org.junit.jupiter.api.Test;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

class DashboardControllerTest {

    private final DashboardService service =
            mock(DashboardService.class);

    private final MockMvc mockMvc =
            MockMvcBuilders.standaloneSetup(
                            new DashboardController(service))
                    .build();

    @Test
    void obtenerDashboardCorrectamente() throws Exception {

        when(service.obtenerResumen())
                .thenReturn(new DashboardDTO(5, 2, 1, 1, 1));

        mockMvc.perform(get("/api/dashboard"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalVehiculos").value(5))
                .andExpect(jsonPath("$.vigentes").value(2))
                .andExpect(jsonPath("$.porVencer").value(1))
                .andExpect(jsonPath("$.vencidos").value(1))
                .andExpect(jsonPath("$.sinVencimientos").value(1));

        verify(service).obtenerResumen();
    }

    @Test
    void obtenerDashboardSinVehiculos() throws Exception {

        when(service.obtenerResumen())
                .thenReturn(new DashboardDTO(0, 0, 0, 0, 0));

        mockMvc.perform(get("/api/dashboard"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalVehiculos").value(0))
                .andExpect(jsonPath("$.vigentes").value(0))
                .andExpect(jsonPath("$.porVencer").value(0))
                .andExpect(jsonPath("$.vencidos").value(0))
                .andExpect(jsonPath("$.sinVencimientos").value(0));
    }
}