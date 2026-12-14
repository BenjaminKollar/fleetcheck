package com.example.gestion_flota.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Primary;
import org.springframework.stereotype.Service;

// Versión "de mentira": en vez de mandar un correo, lo escribe en la terminal.
// Es la que se usa por defecto, así que nadie manda correos reales por accidente
// y las pruebas no necesitan claves ni internet.
@Service
@Primary
@ConditionalOnProperty(name = "alertas.correo.proveedor", havingValue = "consola", matchIfMissing = true)
public class CorreoEnConsola implements EnviadorCorreo {

    private static final Logger log = LoggerFactory.getLogger(CorreoEnConsola.class);

    @Override
    public void enviar(String destinatario, String asunto, String mensaje) {
        log.info("[CORREO SIMULADO] Para: {} | Asunto: {} | Mensaje: {}", destinatario, asunto, mensaje);
    }
}