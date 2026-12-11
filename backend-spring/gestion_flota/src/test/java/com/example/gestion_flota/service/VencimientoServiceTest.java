package com.example.gestion_flota.service;

import com.example.gestion_flota.entity.TipoVencimiento;
import com.example.gestion_flota.entity.Vehiculo;
import com.example.gestion_flota.entity.Vencimiento;
import com.example.gestion_flota.repository.VehiculoRepository;
import com.example.gestion_flota.repository.VencimientoRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

// Pruebas unitarias del servicio. Los repositorios son "mocks": simulacros que
// responden lo que nosotros les indicamos, así no se necesita una base de datos real.
@ExtendWith(MockitoExtension.class)
class VencimientoServiceTest {

    @Mock
    private VencimientoRepository vencimientoRepository;

    @Mock
    private VehiculoRepository vehiculoRepository;

    @InjectMocks
    private VencimientoService vencimientoService;

    // Arma un vencimiento válido que apunta al vehículo con el id indicado
    private Vencimiento vencimientoValido(Long vehiculoId) {
        Vehiculo vehiculoSoloConId = new Vehiculo();
        vehiculoSoloConId.setId(vehiculoId);

        Vencimiento vencimiento = new Vencimiento();
        vencimiento.setTipo(TipoVencimiento.REVISION_TECNICA);
        vencimiento.setFechaVencimiento(LocalDate.of(2027, 6, 1));
        vencimiento.setVehiculo(vehiculoSoloConId);
        return vencimiento;
    }

    @Test
    void registrarVencimiento_datosValidos_guardaYAsociaElVehiculo() {
        Vehiculo vehiculoReal = new Vehiculo();
        vehiculoReal.setId(1L);
        vehiculoReal.setPatente("TEST01");
        Vencimiento vencimiento = vencimientoValido(1L);

        when(vehiculoRepository.findById(1L)).thenReturn(Optional.of(vehiculoReal));
        when(vencimientoRepository.save(any(Vencimiento.class))).thenAnswer(inv -> inv.getArgument(0));

        Vencimiento resultado = vencimientoService.registrarVencimiento(vencimiento);

        assertEquals("TEST01", resultado.getVehiculo().getPatente());
        verify(vencimientoRepository).save(vencimiento);
    }

    @Test
    void registrarVencimiento_sinTipo_lanzaError() {
        Vencimiento vencimiento = vencimientoValido(1L);
        vencimiento.setTipo(null);

        IllegalArgumentException error = assertThrows(IllegalArgumentException.class,
                () -> vencimientoService.registrarVencimiento(vencimiento));

        assertEquals("El tipo de vencimiento es obligatorio.", error.getMessage());
        verify(vencimientoRepository, never()).save(any());
    }

    @Test
    void registrarVencimiento_sinFecha_lanzaError() {
        Vencimiento vencimiento = vencimientoValido(1L);
        vencimiento.setFechaVencimiento(null);

        IllegalArgumentException error = assertThrows(IllegalArgumentException.class,
                () -> vencimientoService.registrarVencimiento(vencimiento));

        assertEquals("La fecha de vencimiento es obligatoria.", error.getMessage());
        verify(vencimientoRepository, never()).save(any());
    }

    @Test
    void registrarVencimiento_renovacionPosteriorAlVencimiento_lanzaError() {
        Vencimiento vencimiento = vencimientoValido(1L);
        vencimiento.setFechaUltimaRenovacion(LocalDate.of(2027, 7, 1));

        IllegalArgumentException error = assertThrows(IllegalArgumentException.class,
                () -> vencimientoService.registrarVencimiento(vencimiento));

        assertEquals("La fecha de última renovación no puede ser posterior al vencimiento.", error.getMessage());
        verify(vencimientoRepository, never()).save(any());
    }

    @Test
    void registrarVencimiento_sinVehiculo_lanzaError() {
        Vencimiento vencimiento = vencimientoValido(1L);
        vencimiento.setVehiculo(null);

        IllegalArgumentException error = assertThrows(IllegalArgumentException.class,
                () -> vencimientoService.registrarVencimiento(vencimiento));

        assertEquals("Debes indicar el vehículo (vehiculo.id).", error.getMessage());
        verify(vencimientoRepository, never()).save(any());
    }

    @Test
    void registrarVencimiento_vehiculoInexistente_lanzaError() {
        Vencimiento vencimiento = vencimientoValido(99L);
        when(vehiculoRepository.findById(99L)).thenReturn(Optional.empty());

        IllegalArgumentException error = assertThrows(IllegalArgumentException.class,
                () -> vencimientoService.registrarVencimiento(vencimiento));

        assertEquals("No existe un vehículo con id 99.", error.getMessage());
        verify(vencimientoRepository, never()).save(any());
    }
}