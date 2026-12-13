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
import com.example.gestion_flota.service.EvaluadorVencimientosService;
import com.example.gestion_flota.service.ResendEnviadorCorreo;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.client.RestClient;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.header;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.jsonPath;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.method;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withStatus;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess;

// PRUEBAS DE INTEGRACIÓN - Caso de uso: Enviar Alertas por Correo.
// Son reales: el evaluador, el cliente de Resend (ResendEnviadorCorreo) y los repositorios con la
// base de datos (H2 en memoria). Lo único falso es el servidor de Resend (MockRestServiceServer):
// así se verifica la petición HTTP que se enviaría, sin mandar correos ni usar la clave verdadera.
@SpringBootTest(properties = {"app.init-data.enabled=false", "alertas.planificador.activo=false"})
@Transactional
class EnviarAlertasIntegrationTest {

    private static final LocalDate HOY = LocalDate.of(2026, 12, 14);

    @Autowired
    private VehiculoRepository vehiculoRepository;

    @Autowired
    private VencimientoRepository vencimientoRepository;

    @Autowired
    private ConfiguracionAlertaRepository configuracionAlertaRepository;

    @Autowired
    private RegistroAlertaRepository registroAlertaRepository;

    private MockRestServiceServer servidorResend;
    private EvaluadorVencimientosService evaluador;

    // Arma un evaluador cuyo "enchufe de correo" es el cliente real de Resend,
    // pero conectado a un servidor falso en vez de a internet.
    @BeforeEach
    void armarEvaluadorConResendFalso() {
        RestClient.Builder constructor = ResendEnviadorCorreo.constructorDeCliente("clave-de-prueba");
        servidorResend = MockRestServiceServer.bindTo(constructor).build();
        ResendEnviadorCorreo enviador = new ResendEnviadorCorreo(constructor.build(), "onboarding@resend.dev");

        evaluador = new EvaluadorVencimientosService(vencimientoRepository, configuracionAlertaRepository,
                registroAlertaRepository, enviador);
    }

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
    void enviarAlerta_resendResponde200_mandaLaPeticionCorrectaYRegistraComoEnviada() {
        Vencimiento vencimiento = crearVencimientoEn(5);
        String correo = correoUnico();
        programarAlerta(vencimiento.getVehiculo(), correo, 7);

        servidorResend.expect(requestTo("https://api.resend.com/emails"))
                .andExpect(method(HttpMethod.POST))
                .andExpect(header("Authorization", "Bearer clave-de-prueba"))
                .andExpect(jsonPath("$.from").value("onboarding@resend.dev"))
                .andExpect(jsonPath("$.to[0]").value(correo))
                .andRespond(withSuccess("{\"id\":\"abc123\"}", MediaType.APPLICATION_JSON));

        evaluador.evaluar(HOY);

        servidorResend.verify();
        List<RegistroAlerta> registros = registroAlertaRepository.findByVencimientoId(vencimiento.getId());
        assertEquals(1, registros.size());
        assertEquals(EstadoEnvio.ENVIADA, registros.get(0).getEstado());
    }

    @Test
    void enviarAlerta_resendRechazaElDestinatario_registraErrorConElMotivo() {
        Vencimiento vencimiento = crearVencimientoEn(5);
        programarAlerta(vencimiento.getVehiculo(), correoUnico(), 7);

        servidorResend.expect(requestTo("https://api.resend.com/emails"))
                .andRespond(withStatus(HttpStatus.FORBIDDEN)
                        .contentType(MediaType.APPLICATION_JSON)
                        .body("{\"message\":\"You can only send testing emails to your own email address\"}"));

        evaluador.evaluar(HOY);

        servidorResend.verify();
        List<RegistroAlerta> registros = registroAlertaRepository.findByVencimientoId(vencimiento.getId());
        assertEquals(1, registros.size());
        assertEquals(EstadoEnvio.ERROR, registros.get(0).getEstado());
        assertTrue(registros.get(0).getDetalle().contains("403"));
    }
}