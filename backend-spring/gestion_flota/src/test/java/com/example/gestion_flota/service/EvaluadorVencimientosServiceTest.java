package com.example.gestion_flota.service;

import com.example.gestion_flota.entity.ConfiguracionAlerta;
import com.example.gestion_flota.entity.EstadoEnvio;
import com.example.gestion_flota.entity.RegistroAlerta;
import com.example.gestion_flota.entity.TipoVencimiento;
import com.example.gestion_flota.entity.Vehiculo;
import com.example.gestion_flota.entity.Vencimiento;
import com.example.gestion_flota.repository.ConfiguracionAlertaRepository;
import com.example.gestion_flota.repository.RegistroAlertaRepository;
import com.example.gestion_flota.repository.VencimientoRepository;
import com.example.gestion_flota.service.EvaluadorVencimientosService.ResultadoEvaluacion;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

// Pruebas unitarias del evaluador. Todo está simulado (repositorios y envío de correo),
// y "hoy" es una fecha fija, así que el resultado es siempre el mismo.
@ExtendWith(MockitoExtension.class)
class EvaluadorVencimientosServiceTest {

    private static final LocalDate HOY = LocalDate.of(2026, 12, 14);

    @Mock
    private VencimientoRepository vencimientoRepository;

    @Mock
    private ConfiguracionAlertaRepository configuracionAlertaRepository;

    @Mock
    private RegistroAlertaRepository registroAlertaRepository;

    @Mock
    private EnviadorCorreo enviadorCorreo;

    @InjectMocks
    private EvaluadorVencimientosService evaluador;

    private Vehiculo vehiculo() {
        Vehiculo vehiculo = new Vehiculo();
        vehiculo.setId(1L);
        vehiculo.setPatente("TEST01");
        return vehiculo;
    }

    // Un vencimiento que cae dentro de "dias" días desde HOY (negativo = ya venció)
    private Vencimiento vencimientoEn(int dias) {
        Vencimiento vencimiento = new Vencimiento();
        vencimiento.setId(10L);
        vencimiento.setTipo(TipoVencimiento.REVISION_TECNICA);
        vencimiento.setFechaVencimiento(HOY.plusDays(dias));
        vencimiento.setVehiculo(vehiculo());
        return vencimiento;
    }

    private ConfiguracionAlerta alerta(String correo, int diasAntes) {
        ConfiguracionAlerta configuracion = new ConfiguracionAlerta();
        configuracion.setCorreo(correo);
        configuracion.setDiasAntes(diasAntes);
        configuracion.setVehiculo(vehiculo());
        return configuracion;
    }

    @Test
    void evaluar_vencimientoDentroDelPlazo_enviaYRegistraComoEnviada() {
        when(vencimientoRepository.findAll()).thenReturn(List.of(vencimientoEn(5)));
        when(configuracionAlertaRepository.findAll()).thenReturn(List.of(alerta("ana@empresa.cl", 7)));

        ResultadoEvaluacion resultado = evaluador.evaluar(HOY);

        verify(enviadorCorreo).enviar(eq("ana@empresa.cl"), anyString(), anyString());
        ArgumentCaptor<RegistroAlerta> captor = ArgumentCaptor.forClass(RegistroAlerta.class);
        verify(registroAlertaRepository).save(captor.capture());
        assertEquals(EstadoEnvio.ENVIADA, captor.getValue().getEstado());
        assertEquals(HOY.plusDays(5), captor.getValue().getFechaVencimientoAlertada());
        assertEquals(1, resultado.alertasEnviadas());
        assertEquals(0, resultado.alertasConError());
    }

    @Test
    void evaluar_todaviaNoLlegaElMomento_noEnviaNada() {
        when(vencimientoRepository.findAll()).thenReturn(List.of(vencimientoEn(30)));
        when(configuracionAlertaRepository.findAll()).thenReturn(List.of(alerta("ana@empresa.cl", 7)));

        ResultadoEvaluacion resultado = evaluador.evaluar(HOY);

        verify(enviadorCorreo, never()).enviar(anyString(), anyString(), anyString());
        verify(registroAlertaRepository, never()).save(any());
        assertEquals(0, resultado.alertasEnviadas());
    }

    @Test
    void evaluar_vencimientoYaVencido_tambienAvisa() {
        when(vencimientoRepository.findAll()).thenReturn(List.of(vencimientoEn(-3)));
        when(configuracionAlertaRepository.findAll()).thenReturn(List.of(alerta("ana@empresa.cl", 7)));

        ResultadoEvaluacion resultado = evaluador.evaluar(HOY);

        verify(enviadorCorreo).enviar(eq("ana@empresa.cl"), anyString(), anyString());
        assertEquals(1, resultado.alertasEnviadas());
    }

    @Test
    void evaluar_variasAnticipaciones_avisaSoloLasQueYaCorresponden() {
        // Faltan 3 días: la alerta de "7 días antes" ya corresponde; la de "1 día antes" todavía no
        when(vencimientoRepository.findAll()).thenReturn(List.of(vencimientoEn(3)));
        when(configuracionAlertaRepository.findAll())
                .thenReturn(List.of(alerta("ana@empresa.cl", 7), alerta("ana@empresa.cl", 1)));

        ResultadoEvaluacion resultado = evaluador.evaluar(HOY);

        assertEquals(1, resultado.alertasEnviadas());
        ArgumentCaptor<RegistroAlerta> captor = ArgumentCaptor.forClass(RegistroAlerta.class);
        verify(registroAlertaRepository).save(captor.capture());
        assertEquals(7, captor.getValue().getDiasAntes());
    }

    @Test
    void evaluar_avisoYaEnviado_noLoRepite() {
        when(vencimientoRepository.findAll()).thenReturn(List.of(vencimientoEn(5)));
        when(configuracionAlertaRepository.findAll()).thenReturn(List.of(alerta("ana@empresa.cl", 7)));
        when(registroAlertaRepository
                .existsByVencimientoIdAndCorreoAndDiasAntesAndFechaVencimientoAlertadaAndEstado(
                        10L, "ana@empresa.cl", 7, HOY.plusDays(5), EstadoEnvio.ENVIADA))
                .thenReturn(true);

        ResultadoEvaluacion resultado = evaluador.evaluar(HOY);

        verify(enviadorCorreo, never()).enviar(anyString(), anyString(), anyString());
        assertEquals(0, resultado.alertasEnviadas());
    }

    @Test
    void evaluar_fallaElCorreo_registraErrorYSigueConLosDemas() {
        when(vencimientoRepository.findAll()).thenReturn(List.of(vencimientoEn(5)));
        when(configuracionAlertaRepository.findAll())
                .thenReturn(List.of(alerta("falla@empresa.cl", 7), alerta("ok@empresa.cl", 7)));
        // La primera llamada al envío falla; la segunda funciona
        doThrow(new IllegalStateException("Servicio de correo caído"))
                .doNothing()
                .when(enviadorCorreo).enviar(anyString(), anyString(), anyString());

        ResultadoEvaluacion resultado = evaluador.evaluar(HOY);

        ArgumentCaptor<RegistroAlerta> captor = ArgumentCaptor.forClass(RegistroAlerta.class);
        verify(registroAlertaRepository, times(2)).save(captor.capture());
        List<RegistroAlerta> guardados = captor.getAllValues();
        assertEquals(EstadoEnvio.ERROR, guardados.get(0).getEstado());
        assertEquals("Servicio de correo caído", guardados.get(0).getDetalle());
        assertEquals(EstadoEnvio.ENVIADA, guardados.get(1).getEstado());
        assertEquals(1, resultado.alertasEnviadas());
        assertEquals(1, resultado.alertasConError());
    }

    @Test
    void evaluar_vehiculoSinDestinatarios_noEnviaNadaYLoCuenta() {
        when(vencimientoRepository.findAll()).thenReturn(List.of(vencimientoEn(5)));
        when(configuracionAlertaRepository.findAll()).thenReturn(List.of());

        ResultadoEvaluacion resultado = evaluador.evaluar(HOY);

        verify(enviadorCorreo, never()).enviar(anyString(), anyString(), anyString());
        assertEquals(1, resultado.vencimientosSinDestinatarios());
    }
}