package com.example.gestion_flota.service;

import com.example.gestion_flota.entity.ConfiguracionAlerta;
import com.example.gestion_flota.entity.Vehiculo;
import com.example.gestion_flota.repository.ConfiguracionAlertaRepository;
import com.example.gestion_flota.repository.VehiculoRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

// Pruebas unitarias del servicio de alertas. Los repositorios son "mocks" (simulacros),
// así que no se necesita base de datos real.
@ExtendWith(MockitoExtension.class)
class ConfiguracionAlertaServiceTest {

    @Mock
    private ConfiguracionAlertaRepository configuracionAlertaRepository;

    @Mock
    private VehiculoRepository vehiculoRepository;

    @InjectMocks
    private ConfiguracionAlertaService configuracionAlertaService;

    // Arma una configuración válida que apunta al vehículo con el id indicado
    private ConfiguracionAlerta configuracionValida(Long vehiculoId) {
        Vehiculo vehiculoSoloConId = new Vehiculo();
        vehiculoSoloConId.setId(vehiculoId);

        ConfiguracionAlerta configuracion = new ConfiguracionAlerta();
        configuracion.setCorreo("ana@empresa.cl");
        configuracion.setDiasAntes(7);
        configuracion.setVehiculo(vehiculoSoloConId);
        return configuracion;
    }

    @Test
    void crearConfiguracion_datosValidos_guardaConCorreoNormalizado() {
        Vehiculo vehiculoReal = new Vehiculo();
        vehiculoReal.setId(1L);
        vehiculoReal.setPatente("TEST01");
        ConfiguracionAlerta configuracion = configuracionValida(1L);
        configuracion.setCorreo("  Ana@Empresa.CL ");

        when(vehiculoRepository.findById(1L)).thenReturn(Optional.of(vehiculoReal));
        when(configuracionAlertaRepository.existsByVehiculoIdAndCorreoAndDiasAntes(1L, "ana@empresa.cl", 7))
                .thenReturn(false);
        when(configuracionAlertaRepository.save(any(ConfiguracionAlerta.class))).thenAnswer(inv -> inv.getArgument(0));

        ConfiguracionAlerta resultado = configuracionAlertaService.crearConfiguracion(configuracion);

        assertEquals("ana@empresa.cl", resultado.getCorreo());
        assertEquals("TEST01", resultado.getVehiculo().getPatente());
        verify(configuracionAlertaRepository).save(configuracion);
    }

    @Test
    void crearConfiguracion_sinDiasAntes_lanzaError() {
        ConfiguracionAlerta configuracion = configuracionValida(1L);
        configuracion.setDiasAntes(null);

        assertThrows(IllegalArgumentException.class,
                () -> configuracionAlertaService.crearConfiguracion(configuracion));

        verify(configuracionAlertaRepository, never()).save(any());
    }

    @Test
    void crearConfiguracion_sinCorreo_lanzaError() {
        ConfiguracionAlerta configuracion = configuracionValida(1L);
        configuracion.setCorreo(null);

        IllegalArgumentException error = assertThrows(IllegalArgumentException.class,
                () -> configuracionAlertaService.crearConfiguracion(configuracion));

        assertEquals("El correo es obligatorio.", error.getMessage());
        verify(configuracionAlertaRepository, never()).save(any());
    }

    @Test
    void crearConfiguracion_correoSinFormatoValido_lanzaError() {
        ConfiguracionAlerta configuracion = configuracionValida(1L);
        configuracion.setCorreo("ana-empresa.cl");

        IllegalArgumentException error = assertThrows(IllegalArgumentException.class,
                () -> configuracionAlertaService.crearConfiguracion(configuracion));

        assertEquals("El correo no tiene un formato válido.", error.getMessage());
        verify(configuracionAlertaRepository, never()).save(any());
    }

    @Test
    void crearConfiguracion_diasNegativos_lanzaError() {
        ConfiguracionAlerta configuracion = configuracionValida(1L);
        configuracion.setDiasAntes(-1);

        IllegalArgumentException error = assertThrows(IllegalArgumentException.class,
                () -> configuracionAlertaService.crearConfiguracion(configuracion));

        assertEquals("Los días de anticipación deben estar entre 0 y 365.", error.getMessage());
        verify(configuracionAlertaRepository, never()).save(any());
    }

    @Test
    void crearConfiguracion_diasSobreElMaximo_lanzaError() {
        ConfiguracionAlerta configuracion = configuracionValida(1L);
        configuracion.setDiasAntes(366);

        IllegalArgumentException error = assertThrows(IllegalArgumentException.class,
                () -> configuracionAlertaService.crearConfiguracion(configuracion));

        assertEquals("Los días de anticipación deben estar entre 0 y 365.", error.getMessage());
        verify(configuracionAlertaRepository, never()).save(any());
    }

    @Test
    void crearConfiguracion_sinVehiculo_lanzaError() {
        ConfiguracionAlerta configuracion = configuracionValida(1L);
        configuracion.setVehiculo(null);

        IllegalArgumentException error = assertThrows(IllegalArgumentException.class,
                () -> configuracionAlertaService.crearConfiguracion(configuracion));

        assertEquals("Debes indicar el vehículo (vehiculo.id).", error.getMessage());
        verify(configuracionAlertaRepository, never()).save(any());
    }

    @Test
    void crearConfiguracion_vehiculoInexistente_lanzaError() {
        ConfiguracionAlerta configuracion = configuracionValida(99L);
        when(vehiculoRepository.findById(99L)).thenReturn(Optional.empty());

        IllegalArgumentException error = assertThrows(IllegalArgumentException.class,
                () -> configuracionAlertaService.crearConfiguracion(configuracion));

        assertEquals("No existe un vehículo con id 99.", error.getMessage());
        verify(configuracionAlertaRepository, never()).save(any());
    }

    @Test
    void crearConfiguracion_configuracionDuplicada_lanzaConflicto() {
        Vehiculo vehiculoReal = new Vehiculo();
        vehiculoReal.setId(1L);
        ConfiguracionAlerta configuracion = configuracionValida(1L);

        when(vehiculoRepository.findById(1L)).thenReturn(Optional.of(vehiculoReal));
        when(configuracionAlertaRepository.existsByVehiculoIdAndCorreoAndDiasAntes(1L, "ana@empresa.cl", 7))
                .thenReturn(true);

        IllegalStateException error = assertThrows(IllegalStateException.class,
                () -> configuracionAlertaService.crearConfiguracion(configuracion));

        assertEquals("Ya existe una alerta para ese correo con esa anticipación en este vehículo.",
                error.getMessage());
        verify(configuracionAlertaRepository, never()).save(any());
    }

    @Test
    void eliminarConfiguracion_existente_laBorra() {
        when(configuracionAlertaRepository.existsById(5L)).thenReturn(true);

        configuracionAlertaService.eliminarConfiguracion(5L);

        verify(configuracionAlertaRepository).deleteById(5L);
    }

    @Test
    void eliminarConfiguracion_inexistente_lanzaError() {
        when(configuracionAlertaRepository.existsById(99L)).thenReturn(false);

        IllegalArgumentException error = assertThrows(IllegalArgumentException.class,
                () -> configuracionAlertaService.eliminarConfiguracion(99L));

        assertEquals("No existe una configuración de alerta con id 99.", error.getMessage());
        verify(configuracionAlertaRepository, never()).deleteById(any());
    }

    @Test
    void obtenerPorVehiculo_devuelveLasConfiguracionesDelRepositorio() {
        ConfiguracionAlerta configuracion = configuracionValida(1L);
        when(configuracionAlertaRepository.findByVehiculoId(1L)).thenReturn(List.of(configuracion));

        List<ConfiguracionAlerta> resultado = configuracionAlertaService.obtenerPorVehiculo(1L);

        assertEquals(1, resultado.size());
    }
}
