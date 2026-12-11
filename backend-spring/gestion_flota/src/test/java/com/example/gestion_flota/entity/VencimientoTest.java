package com.example.gestion_flota.entity;

import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;

// Pruebas unitarias de la lógica de la entidad Vencimiento.
// No necesitan base de datos ni servidor: solo crean objetos y comprueban resultados.
class VencimientoTest {

    // Fecha fija de "hoy" para que los tests den siempre el mismo resultado
    private static final LocalDate HOY = LocalDate.of(2026, 12, 4);

    private Vencimiento vencimientoCon(LocalDate fechaVencimiento) {
        Vencimiento vencimiento = new Vencimiento();
        vencimiento.setFechaVencimiento(fechaVencimiento);
        return vencimiento;
    }

    @Test
    void diasRestantes_fechaFutura_devuelveDiasPositivos() {
        assertEquals(5, vencimientoCon(HOY.plusDays(5)).diasRestantes(HOY));
    }

    @Test
    void diasRestantes_fechaPasada_devuelveNegativo() {
        assertEquals(-3, vencimientoCon(HOY.minusDays(3)).diasRestantes(HOY));
    }

    @Test
    void diasRestantes_venceHoy_devuelveCero() {
        assertEquals(0, vencimientoCon(HOY).diasRestantes(HOY));
    }

    @Test
    void estado_fechaMuyPasada_esVencido() {
        assertEquals(EstadoVencimiento.VENCIDO, vencimientoCon(HOY.minusDays(20)).estado(HOY));
    }

    @Test
    void estado_vencioAyer_esVencido() {
        assertEquals(EstadoVencimiento.VENCIDO, vencimientoCon(HOY.minusDays(1)).estado(HOY));
    }

    @Test
    void estado_venceHoy_esPorVencer() {
        assertEquals(EstadoVencimiento.POR_VENCER, vencimientoCon(HOY).estado(HOY));
    }

    @Test
    void estado_justoEnElLimite_esPorVencer() {
        assertEquals(EstadoVencimiento.POR_VENCER,
                vencimientoCon(HOY.plusDays(Vencimiento.DIAS_POR_VENCER)).estado(HOY));
    }

    @Test
    void estado_unDiaMasQueElLimite_esVigente() {
        assertEquals(EstadoVencimiento.VIGENTE,
                vencimientoCon(HOY.plusDays(Vencimiento.DIAS_POR_VENCER + 1)).estado(HOY));
    }

    @Test
    void estado_fechaLejana_esVigente() {
        assertEquals(EstadoVencimiento.VIGENTE, vencimientoCon(HOY.plusMonths(6)).estado(HOY));
    }
}