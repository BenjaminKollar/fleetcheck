package com.example.gestion_flota.service;

import com.example.gestion_flota.entity.ConfiguracionAlerta;
import com.example.gestion_flota.entity.EstadoEnvio;
import com.example.gestion_flota.entity.RegistroAlerta;
import com.example.gestion_flota.entity.Vencimiento;
import com.example.gestion_flota.repository.ConfiguracionAlertaRepository;
import com.example.gestion_flota.repository.RegistroAlertaRepository;
import com.example.gestion_flota.repository.VencimientoRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.stream.Collectors;

// Caso de uso: Evaluar Vencimientos.
// Regla: se avisa cuando  diasRestantes <= diasAntes  y ese aviso no salió antes con éxito.
// (Con "<=" y no "==", si el sistema estuvo apagado el día justo, el aviso sale cuando vuelve.)
@Service
public class EvaluadorVencimientosService {

    private static final Logger log = LoggerFactory.getLogger(EvaluadorVencimientosService.class);
    private static final ZoneId ZONA_CHILE = ZoneId.of("America/Santiago");
    private static final DateTimeFormatter FORMATO_FECHA = DateTimeFormatter.ofPattern("dd-MM-yyyy");
    private static final int LARGO_MAXIMO_DETALLE = 500; // el largo de la columna "detalle"

    // Resumen de una revisión. Sirve para las pruebas y para mostrar en la demo.
    public record ResultadoEvaluacion(int vencimientosRevisados, int alertasEnviadas,
                                      int alertasConError, int vencimientosSinDestinatarios) {
    }

    private final VencimientoRepository vencimientoRepository;
    private final ConfiguracionAlertaRepository configuracionAlertaRepository;
    private final RegistroAlertaRepository registroAlertaRepository;
    private final EnviadorCorreo enviadorCorreo;

    public EvaluadorVencimientosService(VencimientoRepository vencimientoRepository,
                                        ConfiguracionAlertaRepository configuracionAlertaRepository,
                                        RegistroAlertaRepository registroAlertaRepository,
                                        EnviadorCorreo enviadorCorreo) {
        this.vencimientoRepository = vencimientoRepository;
        this.configuracionAlertaRepository = configuracionAlertaRepository;
        this.registroAlertaRepository = registroAlertaRepository;
        this.enviadorCorreo = enviadorCorreo;
    }

    // "hoy" llega como parámetro para poder probar con fechas fijas (igual que en Vencimiento).
    // No es @Transactional a propósito: cada registro se guarda por separado, así un fallo
    // en un envío no deshace los registros de los envíos anteriores.
    public ResultadoEvaluacion evaluar(LocalDate hoy) {
        // Una sola consulta con todas las alertas programadas, agrupadas por vehículo
        Map<Long, List<ConfiguracionAlerta>> configuracionesPorVehiculo =
                configuracionAlertaRepository.findAll().stream()
                        .collect(Collectors.groupingBy(c -> c.getVehiculo().getId()));

        int revisados = 0;
        int enviadas = 0;
        int errores = 0;
        int sinDestinatarios = 0;

        for (Vencimiento vencimiento : vencimientoRepository.findAll()) {
            revisados++;
            List<ConfiguracionAlerta> configuraciones = configuracionesPorVehiculo
                    .getOrDefault(vencimiento.getVehiculo().getId(), List.of());

            if (configuraciones.isEmpty()) {
                sinDestinatarios++;
                log.info("Vencimiento {} del vehículo {}: no hay destinatarios configurados.",
                        vencimiento.getId(), vencimiento.getVehiculo().getPatente());
                continue;
            }

            int diasRestantes = vencimiento.diasRestantes(hoy);
            for (ConfiguracionAlerta configuracion : configuraciones) {
                if (diasRestantes > configuracion.getDiasAntes()) {
                    continue; // Todavía no llega el momento de avisar
                }
                if (yaFueEnviada(vencimiento, configuracion)) {
                    continue; // Este aviso ya salió con éxito: no se repite
                }
                if (enviarYRegistrar(vencimiento, configuracion, diasRestantes) == EstadoEnvio.ENVIADA) {
                    enviadas++;
                } else {
                    errores++;
                }
            }
        }
        return new ResultadoEvaluacion(revisados, enviadas, errores, sinDestinatarios);
    }

    // Un intento con estado ERROR NO cuenta como enviado: se reintenta en la próxima revisión.
    private boolean yaFueEnviada(Vencimiento vencimiento, ConfiguracionAlerta configuracion) {
        return registroAlertaRepository
                .existsByVencimientoIdAndCorreoAndDiasAntesAndFechaVencimientoAlertadaAndEstado(
                        vencimiento.getId(), configuracion.getCorreo(), configuracion.getDiasAntes(),
                        vencimiento.getFechaVencimiento(), EstadoEnvio.ENVIADA);
    }

    private EstadoEnvio enviarYRegistrar(Vencimiento vencimiento, ConfiguracionAlerta configuracion,
                                         int diasRestantes) {
        RegistroAlerta registro = new RegistroAlerta();
        registro.setVencimiento(vencimiento);
        registro.setCorreo(configuracion.getCorreo());
        registro.setDiasAntes(configuracion.getDiasAntes());
        registro.setFechaVencimientoAlertada(vencimiento.getFechaVencimiento());
        registro.setFechaEnvio(LocalDateTime.now(ZONA_CHILE));

        try {
            enviadorCorreo.enviar(configuracion.getCorreo(), armarAsunto(vencimiento),
                    armarMensaje(vencimiento, diasRestantes));
            registro.setEstado(EstadoEnvio.ENVIADA);
        } catch (RuntimeException e) {
            // Un fallo de correo no detiene la revisión: queda anotado y se sigue con los demás
            registro.setEstado(EstadoEnvio.ERROR);
            registro.setDetalle(recortar(e.getMessage()));
            log.warn("No se pudo enviar la alerta a {}: {}", configuracion.getCorreo(), e.getMessage());
        }
        registroAlertaRepository.save(registro);
        return registro.getEstado();
    }

    private String armarAsunto(Vencimiento vencimiento) {
        return "Alerta de vencimiento: " + nombreDelTipo(vencimiento)
                + " del vehículo " + vencimiento.getVehiculo().getPatente();
    }

    private String armarMensaje(Vencimiento vencimiento, int diasRestantes) {
        String situacion;
        if (diasRestantes < 0) {
            situacion = "venció hace " + (-diasRestantes) + " día(s)";
        } else if (diasRestantes == 0) {
            situacion = "vence hoy";
        } else {
            situacion = "vence en " + diasRestantes + " día(s)";
        }
        return "El vencimiento de " + nombreDelTipo(vencimiento) + " del vehículo "
                + vencimiento.getVehiculo().getPatente() + " " + situacion
                + " (fecha: " + vencimiento.getFechaVencimiento().format(FORMATO_FECHA) + ").";
    }

    private String nombreDelTipo(Vencimiento vencimiento) {
        return vencimiento.getTipo().name().replace('_', ' ').toLowerCase(Locale.ROOT);
    }

    private String recortar(String texto) {
        if (texto == null) {
            return "Error desconocido al enviar el correo.";
        }
        return texto.length() <= LARGO_MAXIMO_DETALLE ? texto : texto.substring(0, LARGO_MAXIMO_DETALLE);
    }
}