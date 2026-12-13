package com.example.gestion_flota;

import com.example.gestion_flota.entity.*;
import com.example.gestion_flota.repository.*;
import com.example.gestion_flota.service.VehiculoService;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.ZoneId;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@Transactional
class VehiculoRF03IntegrationTest {

    @Autowired
    private VehiculoService vehiculoService;

    @Autowired
    private VehiculoRepository vehiculoRepository;

    @Autowired
    private EmpresaRepository empresaRepository;

    @Autowired
    private VencimientoRepository vencimientoRepository;

    @Test
    void buscarVehiculoConTresFiltros() {

        String codigo = UUID.randomUUID()
                .toString().substring(0, 6);

        Empresa empresa = new Empresa();
        empresa.setNombre("Empresa Test " + codigo);
        empresa = empresaRepository.save(empresa);

        Vehiculo vehiculo = new Vehiculo();
        vehiculo.setPatente(codigo.toUpperCase());
        vehiculo.setTipo("Camioneta");
        vehiculo.setResponsable("Pablo");
        vehiculo.setEmpresa(empresa);

        vehiculo = vehiculoRepository.save(vehiculo);

        Vencimiento vencimiento = new Vencimiento();
        vencimiento.setTipo(TipoVencimiento.REVISION_TECNICA);
        vencimiento.setVehiculo(vehiculo);
        vencimiento.setFechaVencimiento(
                LocalDate.now(ZoneId.of("America/Santiago"))
                        .plusDays(5));

        vencimientoRepository.save(vencimiento);

        List<Vehiculo> resultado =
                vehiculoService.buscarVehiculos(
                        codigo.toLowerCase(),
                        empresa.getId(),
                        EstadoVencimiento.POR_VENCER);

        assertEquals(1, resultado.size());
        assertEquals(vehiculo.getId(), resultado.get(0).getId());
    }

    @Test
    void buscarVehiculoSinCoincidencias() {

        List<Vehiculo> resultado =
                vehiculoService.buscarVehiculos(
                        UUID.randomUUID().toString(),
                        null,
                        EstadoVencimiento.VENCIDO);

        assertTrue(resultado.isEmpty());
    }
}