package com.example.gestion_flota;

import com.example.gestion_flota.controller.VehiculoController;
import com.example.gestion_flota.dto.VehiculoRequestDTO;
import com.example.gestion_flota.entity.Vehiculo;
import com.example.gestion_flota.service.VehiculoService;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.http.HttpStatus;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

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

    private VehiculoRequestDTO crearSolicitud() {
        return new VehiculoRequestDTO(
                "ABCD12",
                "Camioneta",
                "Pablo",
                null);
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
        VehiculoRequestDTO solicitud =
                new VehiculoRequestDTO(
                        "",
                        "Camioneta",
                        "Pablo",
                        null);

        assertEquals(HttpStatus.BAD_REQUEST,
                controller.crearVehiculo(solicitud).getStatusCode());

        verifyNoInteractions(service);
    }

    @Test
    void evitarSobrescrituraDeId() throws Exception {
        MockMvc mockMvc =
                MockMvcBuilders.standaloneSetup(controller).build();

        when(service.registrarVehiculo(any(Vehiculo.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        mockMvc.perform(post("/api/vehiculos")
                        .contentType("application/json")
                        .content("""
                                {
                                    "id": 1,
                                    "patente": "ABCD12",
                                    "tipo": "Camioneta",
                                    "responsable": "Pablo"
                                }
                                """))
                .andExpect(status().isCreated());

        ArgumentCaptor<Vehiculo> captor =
                ArgumentCaptor.forClass(Vehiculo.class);

        verify(service).registrarVehiculo(captor.capture());

        assertNull(captor.getValue().getId());
        assertEquals("ABCD12", captor.getValue().getPatente());
    }

    @Test
    void modificarVehiculoCorrectamente() {
        VehiculoRequestDTO solicitud = crearSolicitud();

        when(service.modificarVehiculo(eq(1L), any(Vehiculo.class)))
                .thenReturn(Optional.of(crearDatos()));

        assertEquals(HttpStatus.OK,
                controller.modificarVehiculo(1L, solicitud)
                        .getStatusCode());

        ArgumentCaptor<Vehiculo> captor =
                ArgumentCaptor.forClass(Vehiculo.class);

        verify(service).modificarVehiculo(eq(1L), captor.capture());

        assertEquals("ABCD12", captor.getValue().getPatente());
        assertEquals("Camioneta", captor.getValue().getTipo());
        assertEquals("Pablo", captor.getValue().getResponsable());
    }

    @Test
    void rechazarModificacionConTipoVacio() {
        VehiculoRequestDTO solicitud =
                new VehiculoRequestDTO(
                        "ABCD12",
                        "",
                        "Pablo",
                        null);

        assertEquals(HttpStatus.BAD_REQUEST,
                controller.modificarVehiculo(1L, solicitud)
                        .getStatusCode());

        verifyNoInteractions(service);
    }

    @Test
    void modificarVehiculoInexistente() {
        VehiculoRequestDTO solicitud = crearSolicitud();

        when(service.modificarVehiculo(eq(99L), any(Vehiculo.class)))
                .thenReturn(Optional.empty());

        assertEquals(HttpStatus.NOT_FOUND,
                controller.modificarVehiculo(99L, solicitud)
                        .getStatusCode());
    }

    @Test
    void rechazarPatenteDuplicadaAlModificar() {
        VehiculoRequestDTO solicitud = crearSolicitud();

        when(service.modificarVehiculo(eq(1L), any(Vehiculo.class)))
                .thenThrow(new IllegalArgumentException(
                        "La patente ya está registrada."));

        assertEquals(HttpStatus.CONFLICT,
                controller.modificarVehiculo(1L, solicitud)
                        .getStatusCode());
    }
    @Test
    void registrarVehiculoConEmpresa() {
        VehiculoRequestDTO solicitud =
                new VehiculoRequestDTO(
                        "ABCD12",
                        "Camioneta",
                        "Pablo",
                        new VehiculoRequestDTO.EmpresaReferencia(1L));

        when(service.registrarVehiculo(any(Vehiculo.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        assertEquals(HttpStatus.CREATED,
                controller.crearVehiculo(solicitud).getStatusCode());

        ArgumentCaptor<Vehiculo> captor =
                ArgumentCaptor.forClass(Vehiculo.class);

        verify(service).registrarVehiculo(captor.capture());

        assertNotNull(captor.getValue().getEmpresa());
        assertEquals(1L, captor.getValue().getEmpresa().getId());
    }

    @Test
    void rechazarSolicitudNula() {
        assertEquals(HttpStatus.BAD_REQUEST,
                controller.crearVehiculo(null).getStatusCode());

        verifyNoInteractions(service);
    }
}