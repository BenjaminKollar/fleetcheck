package com.example.gestion_flota.service;

import com.example.gestion_flota.service.EvaluadorVencimientosService.ResultadoEvaluacion;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.scheduling.annotation.Scheduled;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class PlanificadorAlertasTest {

    @Mock
    private EvaluadorVencimientosService evaluador;

    @InjectMocks
    private PlanificadorAlertas planificador;

    @Test
    void ejecutarRevisionDiaria_pideAlEvaluadorRevisarConLaFechaDeHoy() {
        when(evaluador.evaluar(any(LocalDate.class))).thenReturn(new ResultadoEvaluacion(1, 1, 0, 0));

        planificador.ejecutarRevisionDiaria();

        verify(evaluador).evaluar(any(LocalDate.class));
    }

    // Verifica la programación escrita en la anotación: todos los días a las 08:00, hora de Chile
    @Test
    void ejecutarRevisionDiaria_estaProgramadaParaLas8DeChile() throws NoSuchMethodException {
        Scheduled programacion = PlanificadorAlertas.class
                .getMethod("ejecutarRevisionDiaria").getAnnotation(Scheduled.class);

        assertEquals("${alertas.cron:0 0 8 * * *}", programacion.cron());
        assertEquals("America/Santiago", programacion.zone());
    }
}