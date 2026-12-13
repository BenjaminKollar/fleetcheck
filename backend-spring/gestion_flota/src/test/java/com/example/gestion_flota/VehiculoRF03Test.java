package com.example.gestion_flota;

import com.example.gestion_flota.entity.Vehiculo;
import com.example.gestion_flota.entity.EstadoVencimiento;
import com.example.gestion_flota.repository.VehiculoRepository;
import com.example.gestion_flota.service.VehiculoService;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class VehiculoRF03Test {

    private final VehiculoRepository repository =
            mock(VehiculoRepository.class);

    private final VehiculoService service =
            new VehiculoService(repository);

    @Test
    void listarSinFiltros() {
        Vehiculo vehiculo = new Vehiculo();

        when(repository.findAll())
                .thenReturn(List.of(vehiculo));

        assertEquals(List.of(vehiculo),
                service.buscarVehiculos(null, null, null));
    }

    @Test
    void buscarPorPatente() {
        Vehiculo vehiculo = new Vehiculo();
        vehiculo.setPatente("SUR123");

        when(repository.findByPatenteContainingIgnoreCase("sur"))
                .thenReturn(List.of(vehiculo));

        assertEquals(List.of(vehiculo),
                service.buscarVehiculos("sur", null, null));
    }

    @Test
    void filtrarPorEmpresa() {
        Vehiculo vehiculo = new Vehiculo();

        when(repository.buscarConFiltros(
                eq(""), eq(1L), eq(""),
                any(LocalDate.class), any(LocalDate.class)))
                .thenReturn(List.of(vehiculo));

        assertEquals(List.of(vehiculo),
                service.buscarVehiculos(null, 1L, null));
    }

    @Test
    void filtrarPorEstado() {
        Vehiculo vehiculo = new Vehiculo();

        when(repository.buscarConFiltros(
                eq(""), isNull(), eq("POR_VENCER"),
                any(LocalDate.class), any(LocalDate.class)))
                .thenReturn(List.of(vehiculo));

        assertEquals(List.of(vehiculo),
                service.buscarVehiculos(
                        null, null, EstadoVencimiento.POR_VENCER));
    }

    @Test
    void combinarTresFiltros() {
        Vehiculo vehiculo = new Vehiculo();
        vehiculo.setPatente("SUR123");

        when(repository.buscarConFiltros(
                eq("sur"), eq(1L), eq("POR_VENCER"),
                any(LocalDate.class), any(LocalDate.class)))
                .thenReturn(List.of(vehiculo));

        assertEquals(List.of(vehiculo),
                service.buscarVehiculos(
                        "sur", 1L, EstadoVencimiento.POR_VENCER));
    }

    @Test
    void buscarSinResultados() {
        when(repository.findByPatenteContainingIgnoreCase("ZZZ999"))
                .thenReturn(List.of());

        assertTrue(service.buscarVehiculos(
                "ZZZ999", null, null).isEmpty());
    }
}