package com.example.gestion_flota.integration;

import com.example.gestion_flota.entity.ConfiguracionAlerta;
import com.example.gestion_flota.entity.EstadoEnvio;
import com.example.gestion_flota.entity.RegistroAlerta;
import com.example.gestion_flota.entity.TipoVencimiento;
import com.example.gestion_flota.entity.Vehiculo;
import com.example.gestion_flota.entity.Vencimiento;
import com.example.gestion_flota.repository.ConfiguracionAlertaRepository;
import com.example.gestion_flota.repository.RegistroAlertaRepository;
import com.example.gestion_flota.repository.VehiculoRepository;
import com.example.gestion_flota.repository.VencimientoRepository;
import com.example.gestion_flota.service.EnviadorCorreo;
import com.example.gestion_flota.service.EvaluadorVencimientosService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;

// PRUEBAS DE INTEGRACIÓN - Caso de uso: Evaluar Vencimientos.
// El evaluador, los repositorios y la base de datos (H2 en memoria) son REALES.
// Lo único simulado es el envío del correo (@MockitoBean), para no mandar correos de verdad.
//
// @Transactional: al terminar cada prueba se deshace todo lo que guardó.
// "alertas.planificador.activo=false" apaga el reloj para que no se dispare en medio de la prueba.
//
// Cada prueba usa un correo único y revisa SOLO sus propios datos, porque el evaluador
// recorre todos los vencimientos de la base (incluidos los que ya tengas tú).
@SpringBootTest(properties = {"app.init-data.enabled=false", "alertas.planificador.activo=false"})
@Transactional
class EvaluarVencimientosIntegrationTest {

    // Fecha fija para que el resultado sea siempre el mismo
    private static final LocalDate HOY = LocalDate.of(2026, 12, 14);

    @MockitoBean
    private EnviadorCorreo enviadorCorreo;

    @Autowired
    private EvaluadorVencimientosService evaluador;

    @Autowired
    private VehiculoRepository vehiculoRepository;

    @Autowired
    private VencimientoRepository vencimientoRepository;

    @Autowired
    private ConfiguracionAlertaRepository configuracionAlertaRepository;

    @Autowired
    private RegistroAlertaRepository registroAlertaRepository;

    // Crea en la BD un vehículo con un vencimiento que cae dentro de "dias" días desde HOY
    private Vencimiento crearVencimientoEn(int dias) {
        Vehiculo vehiculo = new Vehiculo();
        vehiculo.setPatente("IT" + UUID.randomUUID().toString().substring(0, 6));
        vehiculo.setTipo("Camion");
        vehiculo = vehiculoRepository.save(vehiculo);

        Vencimiento vencimiento = new Vencimiento();
        vencimiento.setTipo(TipoVencimiento.REVISION_TECNICA);
        vencimiento.setFechaVencimiento(HOY.plusDays(dias));
        vencimiento.setVehiculo(vehiculo);
        return vencimientoRepository.save(vencimiento);
    }

    private void programarAlerta(Vehiculo vehiculo, String correo, int diasAntes) {
        ConfiguracionAlerta configuracion = new ConfiguracionAlerta();
        configuracion.setCorreo(correo);
        configuracion.setDiasAntes(diasAntes);
        configuracion.setVehiculo(vehiculo);
        configuracionAlertaRepository.save(configuracion);
    }

    private String correoUnico() {
        return "it-" + UUID.randomUUID().toString().substring(0, 8) + "@empresa.cl";
    }

    @Test
    void evaluar_alertaQueYaCorresponde_enviaCorreoYDejaRegistroEnLaBD() {
        Vencimiento vencimiento = crearVencimientoEn(5);
        String correo = correoUnico();
        programarAlerta(vencimiento.getVehiculo(), correo, 7);

        evaluador.evaluar(HOY);

        verify(enviadorCorreo).enviar(eq(correo), anyString(), anyString());
        List<RegistroAlerta> registros = registroAlertaRepository.findByVencimientoId(vencimiento.getId());
        assertEquals(1, registros.size());
        assertEquals(EstadoEnvio.ENVIADA, registros.get(0).getEstado());
        assertEquals(correo, registros.get(0).getCorreo());
    }

    @Test
    void evaluar_dosRevisionesSeguidas_noRepiteElAviso() {
        Vencimiento vencimiento = crearVencimientoEn(5);
        String correo = correoUnico();
        programarAlerta(vencimiento.getVehiculo(), correo, 7);

        evaluador.evaluar(HOY);
        evaluador.evaluar(HOY);

        verify(enviadorCorreo, times(1)).enviar(eq(correo), anyString(), anyString());
        assertEquals(1, registroAlertaRepository.findByVencimientoId(vencimiento.getId()).size());
    }

    @Test
    void evaluar_todaviaNoLlegaElMomento_noEnviaNiRegistraNada() {
        Vencimiento vencimiento = crearVencimientoEn(30);
        String correo = correoUnico();
        programarAlerta(vencimiento.getVehiculo(), correo, 7);

        evaluador.evaluar(HOY);

        verify(enviadorCorreo, never()).enviar(eq(correo), anyString(), anyString());
        assertTrue(registroAlertaRepository.findByVencimientoId(vencimiento.getId()).isEmpty());
    }

    @Test
    void evaluar_fallaElCorreo_dejaRegistroConErrorYAlReintentarLoEnvia() {
        Vencimiento vencimiento = crearVencimientoEn(5);
        String correo = correoUnico();
        programarAlerta(vencimiento.getVehiculo(), correo, 7);

        // Primera revisión: el servicio de correo está caído
        doThrow(new IllegalStateException("Servicio de correo caído"))
                .when(enviadorCorreo).enviar(eq(correo), anyString(), anyString());
        evaluador.evaluar(HOY);

        List<RegistroAlerta> despuesDelFallo = registroAlertaRepository.findByVencimientoId(vencimiento.getId());
        assertEquals(1, despuesDelFallo.size());
        assertEquals(EstadoEnvio.ERROR, despuesDelFallo.get(0).getEstado());
        assertEquals("Servicio de correo caído", despuesDelFallo.get(0).getDetalle());

        // Segunda revisión: el servicio ya funciona, así que el aviso se reintenta
        doNothing().when(enviadorCorreo).enviar(eq(correo), anyString(), anyString());
        evaluador.evaluar(HOY);

        List<RegistroAlerta> despuesDelReintento = registroAlertaRepository.findByVencimientoId(vencimiento.getId());
        assertEquals(2, despuesDelReintento.size());
        assertTrue(despuesDelReintento.stream().anyMatch(r -> r.getEstado() == EstadoEnvio.ENVIADA));
    }
}