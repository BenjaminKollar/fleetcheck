package com.example.gestion_flota.service;

import com.example.gestion_flota.service.EvaluadorVencimientosService.ResultadoEvaluacion;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.time.ZoneId;

// El "reloj": cada día pide al evaluador que revise los vencimientos.
// @EnableScheduling activa la ejecución automática de los métodos con @Scheduled.
// Se puede apagar con  alertas.planificador.activo=false  (lo hacen las pruebas).
@Component
@EnableScheduling
@ConditionalOnProperty(name = "alertas.planificador.activo", havingValue = "true", matchIfMissing = true)
public class PlanificadorAlertas {

    private static final Logger log = LoggerFactory.getLogger(PlanificadorAlertas.class);
    private static final ZoneId ZONA_CHILE = ZoneId.of("America/Santiago");

    private final EvaluadorVencimientosService evaluador;

    public PlanificadorAlertas(EvaluadorVencimientosService evaluador) {
        this.evaluador = evaluador;
    }

    // Cron de 6 campos: segundo minuto hora día mes díaSemana.
    // "0 0 8 * * *" = todos los días a las 08:00:00, hora de Chile.
    // Para la demo se puede cambiar sin tocar el código: variable ALERTAS_CRON (ver más abajo).
    @Scheduled(cron = "${alertas.cron:0 0 8 * * *}", zone = "America/Santiago")
    public void ejecutarRevisionDiaria() {
        LocalDate hoy = LocalDate.now(ZONA_CHILE);
        log.info("Iniciando revisión de vencimientos (fecha: {}).", hoy);

        ResultadoEvaluacion resultado = evaluador.evaluar(hoy);

        log.info("Revisión terminada: {} vencimientos revisados, {} alertas enviadas, {} con error, {} sin destinatarios.",
                resultado.vencimientosRevisados(), resultado.alertasEnviadas(),
                resultado.alertasConError(), resultado.vencimientosSinDestinatarios());
    }
}