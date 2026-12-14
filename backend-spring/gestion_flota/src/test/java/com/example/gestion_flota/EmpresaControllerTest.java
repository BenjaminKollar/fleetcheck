package com.example.gestion_flota;

import com.example.gestion_flota.controller.EmpresaController;
import com.example.gestion_flota.dto.EmpresaRequestDTO;
import com.example.gestion_flota.entity.Empresa;
import com.example.gestion_flota.service.EmpresaService;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.http.HttpStatus;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

class EmpresaControllerTest {

    private final EmpresaService service =
            mock(EmpresaService.class);

    private final EmpresaController controller =
            new EmpresaController(service);

    private Empresa crearEmpresa() {
        Empresa empresa = new Empresa();
        empresa.setId(1L);
        empresa.setNombre("Transportes del Sur");
        return empresa;
    }

    @Test
    void listarEmpresasCorrectamente() throws Exception {
        MockMvc mockMvc =
                MockMvcBuilders.standaloneSetup(controller).build();

        when(service.obtenerTodas())
                .thenReturn(List.of(crearEmpresa()));

        mockMvc.perform(get("/api/empresas"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(1))
                .andExpect(jsonPath("$[0].nombre")
                        .value("Transportes del Sur"));
    }

    @Test
    void registrarEmpresaCorrectamente() {
        EmpresaRequestDTO solicitud =
                new EmpresaRequestDTO("Transportes del Sur");

        when(service.registrarEmpresa(any(Empresa.class)))
                .thenReturn(crearEmpresa());

        assertEquals(HttpStatus.CREATED,
                controller.crearEmpresa(solicitud).getStatusCode());

        ArgumentCaptor<Empresa> captor =
                ArgumentCaptor.forClass(Empresa.class);

        verify(service).registrarEmpresa(captor.capture());

        assertEquals("Transportes del Sur",
                captor.getValue().getNombre());

        assertNull(captor.getValue().getId());
    }

    @Test
    void rechazarNombreVacio() {
        EmpresaRequestDTO solicitud =
                new EmpresaRequestDTO("");

        assertEquals(HttpStatus.BAD_REQUEST,
                controller.crearEmpresa(solicitud).getStatusCode());

        verifyNoInteractions(service);
    }

    @Test
    void rechazarEmpresaDuplicada() {
        EmpresaRequestDTO solicitud =
                new EmpresaRequestDTO("Transportes del Sur");

        when(service.registrarEmpresa(any(Empresa.class)))
                .thenThrow(new IllegalArgumentException(
                        "La empresa ya existe."));

        assertEquals(HttpStatus.CONFLICT,
                controller.crearEmpresa(solicitud).getStatusCode());
    }

    @Test
    void evitarSobrescrituraDeId() throws Exception {
        MockMvc mockMvc =
                MockMvcBuilders.standaloneSetup(controller).build();

        when(service.registrarEmpresa(any(Empresa.class)))
                .thenReturn(crearEmpresa());

        mockMvc.perform(post("/api/empresas")
                        .contentType("application/json")
                        .content("""
                                {
                                    "id": 99,
                                    "nombre": "Transportes del Sur"
                                }
                                """))
                .andExpect(status().isCreated());

        ArgumentCaptor<Empresa> captor =
                ArgumentCaptor.forClass(Empresa.class);

        verify(service).registrarEmpresa(captor.capture());

        assertNull(captor.getValue().getId());
    }
    @Test
    void rechazarSolicitudNula() {
        assertEquals(HttpStatus.BAD_REQUEST,
                controller.crearEmpresa(null).getStatusCode());

        verifyNoInteractions(service);
    }

    @Test
    void rechazarNombreNulo() {
        EmpresaRequestDTO solicitud =
                new EmpresaRequestDTO(null);

        assertEquals(HttpStatus.BAD_REQUEST,
                controller.crearEmpresa(solicitud).getStatusCode());

        verifyNoInteractions(service);
    }
}