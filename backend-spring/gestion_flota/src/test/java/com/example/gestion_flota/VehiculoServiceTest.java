package com.example.gestion_flota;

import com.example.gestion_flota.service.VehiculoService;
import com.example.gestion_flota.entity.Vehiculo;
import com.example.gestion_flota.repository.VehiculoRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

public class VehiculoServiceTest {

    @Mock
    private VehiculoRepository vehiculoRepository; // Simulamos la BD

    @InjectMocks
    private VehiculoService vehiculoService; // Inyectamos el mock en el servicio

    @BeforeEach
    public void setUp() {
        MockitoAnnotations.openMocks(this); // Inicializa los mocks antes de cada prueba
    }

    @Test
    public void testRegistrarVehiculoExitoso() {
        Vehiculo vehiculo = new Vehiculo();
        vehiculo.setPatente("ABCD12");

        // Simulamos que la patente NO existe en la BD
        when(vehiculoRepository.existsByPatente("ABCD12")).thenReturn(false);
        // Simulamos que al guardar, nos devuelve el mismo vehículo
        when(vehiculoRepository.save(any(Vehiculo.class))).thenReturn(vehiculo);

        Vehiculo resultado = vehiculoService.registrarVehiculo(vehiculo);

        assertNotNull(resultado);
        assertEquals("ABCD12", resultado.getPatente());
        verify(vehiculoRepository, times(1)).save(vehiculo);
    }

    @Test
    public void testRegistrarVehiculoDuplicado() {
        Vehiculo vehiculo = new Vehiculo();
        vehiculo.setPatente("ABCD12");

        // Simulamos que la patente YA EXISTE en la BD
        when(vehiculoRepository.existsByPatente("ABCD12")).thenReturn(true);

        // Verificamos que lance la excepción
        Exception exception = assertThrows(IllegalArgumentException.class, () -> {
            vehiculoService.registrarVehiculo(vehiculo);
        });

        assertEquals("La patente ABCD12 ya está registrada en el sistema.", exception.getMessage());
        // Verificamos que NUNCA se llamó al método save()
        verify(vehiculoRepository, never()).save(any(Vehiculo.class));
    }
}