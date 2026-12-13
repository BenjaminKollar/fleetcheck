package com.example.gestion_flota;

import com.example.gestion_flota.dto.DashboardDTO;
import com.example.gestion_flota.entity.*;
import com.example.gestion_flota.repository.*;
import com.example.gestion_flota.service.DashboardService;
import com.example.gestion_flota.service.PlanificadorAlertas;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.ZoneId;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest(properties = {
        "spring.datasource.url=jdbc:h2:mem:dashboard_test;MODE=PostgreSQL",
        "spring.datasource.driver-class-name=org.h2.Driver",
        "spring.datasource.username=sa",
        "spring.datasource.password=",
        "spring.jpa.hibernate.ddl-auto=create-drop",
        "spring.jpa.database-platform=org.hibernate.dialect.H2Dialect",
        "spring.jpa.properties.hibernate.dialect=org.hibernate.dialect.H2Dialect"
})
@Transactional
class DashboardIntegrationTest {

    @Autowired
    private DashboardService dashboardService;

    @Autowired
    private VehiculoRepository vehiculoRepository;

    @Autowired
    private VencimientoRepository vencimientoRepository;

    @MockitoBean
    private PlanificadorAlertas planificadorAlertas;

    private Vehiculo crearVehiculo(String patente) {

        Vehiculo vehiculo = new Vehiculo();
        vehiculo.setPatente(patente);
        vehiculo.setTipo("Camioneta");
        vehiculo.setResponsable("Pablo");

        return vehiculoRepository.save(vehiculo);
    }

    private void crearVencimiento(
            Vehiculo vehiculo, int dias,
            TipoVencimiento tipo) {

        Vencimiento vencimiento = new Vencimiento();

        vencimiento.setVehiculo(vehiculo);
        vencimiento.setTipo(tipo);

        vencimiento.setFechaVencimiento(
                LocalDate.now(ZoneId.of("America/Santiago"))
                        .plusDays(dias));

        vencimientoRepository.save(vencimiento);
    }

    @Test
    void calcularDashboardConDatosReales() {

        Vehiculo vigente = crearVehiculo("DASH01");
        Vehiculo porVencer = crearVehiculo("DASH02");
        Vehiculo vencido = crearVehiculo("DASH03");

        crearVehiculo("DASH04");

        crearVencimiento(vigente, 60,
                TipoVencimiento.REVISION_TECNICA);

        crearVencimiento(porVencer, 5,
                TipoVencimiento.REVISION_TECNICA);

        crearVencimiento(vencido, -5,
                TipoVencimiento.REVISION_TECNICA);

        crearVencimiento(vencido, 90,
                TipoVencimiento.PERMISO_CIRCULACION);

        DashboardDTO resultado =
                dashboardService.obtenerResumen();

        assertEquals(4L, resultado.totalVehiculos());
        assertEquals(1L, resultado.vigentes());
        assertEquals(1L, resultado.porVencer());
        assertEquals(1L, resultado.vencidos());
        assertEquals(1L, resultado.sinVencimientos());
    }

    @Test
    void calcularDashboardVacio() {

        DashboardDTO resultado =
                dashboardService.obtenerResumen();

        assertEquals(0L, resultado.totalVehiculos());
        assertEquals(0L, resultado.vigentes());
        assertEquals(0L, resultado.porVencer());
        assertEquals(0L, resultado.vencidos());
        assertEquals(0L, resultado.sinVencimientos());
    }
}