package com.example.gestion_flota;

import com.example.gestion_flota.entity.Vehiculo;
import com.example.gestion_flota.repository.VehiculoRepository;
import com.example.gestion_flota.service.VehiculoService;
import org.junit.jupiter.api.Test;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class VehiculoRF04RF05Test {

    private final VehiculoRepository repository =
            mock(VehiculoRepository.class);

    private final VehiculoService service =
            new VehiculoService(repository);

    @Test
    void consultarVehiculoExistente() {
        Vehiculo vehiculo = new Vehiculo();
        vehiculo.setId(1L);

        when(repository.findById(1L))
                .thenReturn(Optional.of(vehiculo));

        assertEquals(vehiculo, service.obtenerPorId(1L).orElseThrow());
    }

    @Test
    void consultarVehiculoInexistente() {
        when(repository.findById(99L))
                .thenReturn(Optional.empty());

        assertTrue(service.obtenerPorId(99L).isEmpty());
    }

    @Test
    void modificarVehiculoCorrectamente() {
        Vehiculo original = new Vehiculo();
        original.setId(1L);

        Vehiculo datos = new Vehiculo();
        datos.setPatente("ABCD12");
        datos.setTipo("Camioneta");
        datos.setResponsable("Pablo");

        when(repository.findById(1L))
                .thenReturn(Optional.of(original));

        when(repository.findByPatente("ABCD12"))
                .thenReturn(Optional.empty());

        when(repository.save(original))
                .thenReturn(original);

        Vehiculo resultado = service.modificarVehiculo(1L, datos)
                .orElseThrow();

        assertEquals(1L, resultado.getId());
        assertEquals("ABCD12", resultado.getPatente());
        assertEquals("Camioneta", resultado.getTipo());
        assertEquals("Pablo", resultado.getResponsable());

        verify(repository).save(original);
    }

    @Test
    void rechazarPatenteDuplicadaAlModificar() {
        Vehiculo original = new Vehiculo();
        original.setId(1L);

        Vehiculo otro = new Vehiculo();
        otro.setId(2L);

        Vehiculo datos = new Vehiculo();
        datos.setPatente("EFGH34");

        when(repository.findById(1L))
                .thenReturn(Optional.of(original));

        when(repository.findByPatente("EFGH34"))
                .thenReturn(Optional.of(otro));

        assertThrows(IllegalArgumentException.class,
                () -> service.modificarVehiculo(1L, datos));

        verify(repository, never()).save(any(Vehiculo.class));
    }

    @Test
    void modificarVehiculoInexistente() {
        when(repository.findById(99L))
                .thenReturn(Optional.empty());

        assertTrue(service.modificarVehiculo(99L, new Vehiculo())
                .isEmpty());

        verify(repository, never()).save(any(Vehiculo.class));
    }
}