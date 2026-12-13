package com.example.gestion_flota;

import com.example.gestion_flota.dto.DashboardDTO;
import com.example.gestion_flota.entity.Vehiculo;
import com.example.gestion_flota.repository.VehiculoRepository;
import com.example.gestion_flota.service.DashboardService;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class DashboardServiceTest {

    private final VehiculoRepository repository =
            mock(VehiculoRepository.class);

    private final DashboardService service =
            new DashboardService(repository);

    @Test
    void calcularResumenDeFlota() {

        when(repository.count()).thenReturn(5L);

        when(repository.buscarConFiltros(
                eq(""), isNull(), eq("VIGENTE"),
                any(LocalDate.class), any(LocalDate.class)))
                .thenReturn(List.of(new Vehiculo(), new Vehiculo()));

        when(repository.buscarConFiltros(
                eq(""), isNull(), eq("POR_VENCER"),
                any(LocalDate.class), any(LocalDate.class)))
                .thenReturn(List.of(new Vehiculo()));

        when(repository.buscarConFiltros(
                eq(""), isNull(), eq("VENCIDO"),
                any(LocalDate.class), any(LocalDate.class)))
                .thenReturn(List.of(new Vehiculo()));

        DashboardDTO resultado = service.obtenerResumen();

        assertEquals(5L, resultado.totalVehiculos());
        assertEquals(2L, resultado.vigentes());
        assertEquals(1L, resultado.porVencer());
        assertEquals(1L, resultado.vencidos());
        assertEquals(1L, resultado.sinVencimientos());
    }

    @Test
    void dashboardSinVehiculos() {

        when(repository.count()).thenReturn(0L);

        DashboardDTO resultado = service.obtenerResumen();

        assertEquals(0L, resultado.totalVehiculos());
        assertEquals(0L, resultado.vigentes());
        assertEquals(0L, resultado.porVencer());
        assertEquals(0L, resultado.vencidos());
        assertEquals(0L, resultado.sinVencimientos());
    }

    @Test
    void vehiculosSinVencimientos() {

        when(repository.count()).thenReturn(3L);

        DashboardDTO resultado = service.obtenerResumen();

        assertEquals(3L, resultado.totalVehiculos());
        assertEquals(0L, resultado.vigentes());
        assertEquals(0L, resultado.porVencer());
        assertEquals(0L, resultado.vencidos());
        assertEquals(3L, resultado.sinVencimientos());
    }
}