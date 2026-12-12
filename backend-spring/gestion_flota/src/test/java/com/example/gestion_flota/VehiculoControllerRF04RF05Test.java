package com.example.gestion_flota;

import com.example.gestion_flota.controller.VehiculoController;
import com.example.gestion_flota.entity.Vehiculo;
import com.example.gestion_flota.service.VehiculoService;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class VehiculoControllerRF04RF05Test {

    private final VehiculoService service =
            mock(VehiculoService.class);

    private final VehiculoController controller =
            new VehiculoController(service);

    private Vehiculo crearDatos() {
        Vehiculo vehiculo = new Vehiculo();
        vehiculo.setPatente("ABCD12");
        vehiculo.setTipo("Camioneta");
        vehiculo.setResponsable("Pablo");
        return vehiculo;
    }

    @Test
    void consultarVehiculoExistente() {
        Vehiculo vehiculo = crearDatos();

        when(service.obtenerPorId(1L))
                .thenReturn(Optional.of(vehiculo));

        assertEquals(HttpStatus.OK,
                controller.obtenerVehiculo(1L).getStatusCode());
    }

    @Test
    void consultarVehiculoInexistente() {
        when(service.obtenerPorId(99L))
                .thenReturn(Optional.empty());

        assertEquals(HttpStatus.NOT_FOUND,
                controller.obtenerVehiculo(99L).getStatusCode());
    }

    @Test
    void rechazarRegistroConPatenteVacia() {
        Vehiculo vehiculo = crearDatos();
        vehiculo.setPatente("");

        assertEquals(HttpStatus.BAD_REQUEST,
                controller.crearVehiculo(vehiculo).getStatusCode());

        verifyNoInteractions(service);
    }

    @Test
    void evitarSobrescrituraDeId() {
        Vehiculo vehiculo = crearDatos();
        vehiculo.setId(1L);

        when(service.registrarVehiculo(vehiculo))
                .thenReturn(vehiculo);

        assertEquals(HttpStatus.CREATED,
                controller.crearVehiculo(vehiculo).getStatusCode());

        assertNull(vehiculo.getId());
        verify(service).registrarVehiculo(vehiculo);
    }

    @Test
    void modificarVehiculoCorrectamente() {
        Vehiculo datos = crearDatos();

        when(service.modificarVehiculo(1L, datos))
                .thenReturn(Optional.of(datos));

        assertEquals(HttpStatus.OK,
                controller.modificarVehiculo(1L, datos).getStatusCode());
    }

    @Test
    void rechazarModificacionConTipoVacio() {
        Vehiculo datos = crearDatos();
        datos.setTipo("");

        assertEquals(HttpStatus.BAD_REQUEST,
                controller.modificarVehiculo(1L, datos).getStatusCode());

        verifyNoInteractions(service);
    }

    @Test
    void modificarVehiculoInexistente() {
        Vehiculo datos = crearDatos();

        when(service.modificarVehiculo(99L, datos))
                .thenReturn(Optional.empty());

        assertEquals(HttpStatus.NOT_FOUND,
                controller.modificarVehiculo(99L, datos).getStatusCode());
    }

    @Test
    void rechazarPatenteDuplicadaAlModificar() {
        Vehiculo datos = crearDatos();

        when(service.modificarVehiculo(1L, datos))
                .thenThrow(new IllegalArgumentException(
                        "La patente ya está registrada."));

        assertEquals(HttpStatus.CONFLICT,
                controller.modificarVehiculo(1L, datos).getStatusCode());
    }
}