package com.example.gestion_flota.service;

import com.example.gestion_flota.entity.ConfiguracionAlerta;
import com.example.gestion_flota.entity.Vehiculo;
import com.example.gestion_flota.repository.ConfiguracionAlertaRepository;
import com.example.gestion_flota.repository.VehiculoRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Locale;

@Service
public class ConfiguracionAlertaService {

    // Máximo de días de anticipación que se permite programar (un año)
    public static final int MAX_DIAS_ANTES = 365;

    private final ConfiguracionAlertaRepository configuracionAlertaRepository;
    private final VehiculoRepository vehiculoRepository;

    public ConfiguracionAlertaService(ConfiguracionAlertaRepository configuracionAlertaRepository,
                                      VehiculoRepository vehiculoRepository) {
        this.configuracionAlertaRepository = configuracionAlertaRepository;
        this.vehiculoRepository = vehiculoRepository;
    }

    // Listar las alertas programadas de un vehículo
    public List<ConfiguracionAlerta> obtenerPorVehiculo(Long vehiculoId) {
        return configuracionAlertaRepository.findByVehiculoId(vehiculoId);
    }

    // Programar una alerta validando los datos antes de guardar
    public ConfiguracionAlerta crearConfiguracion(ConfiguracionAlerta configuracion) {
        if (configuracion.getCorreo() == null || configuracion.getCorreo().isBlank()) {
            throw new IllegalArgumentException("El correo es obligatorio.");
        }

        // Normalizamos: sin espacios y en minúsculas, para que "Ana@x.cl" y "ana@x.cl"
        // cuenten como el mismo correo. Locale.ROOT hace que funcione igual en cualquier PC.
        String correo = configuracion.getCorreo().trim().toLowerCase(Locale.ROOT);
        if (!tieneFormatoDeCorreo(correo)) {
            throw new IllegalArgumentException("El correo no tiene un formato válido.");
        }

        if (configuracion.getDiasAntes() == null) {
            throw new IllegalArgumentException("Los días de anticipación son obligatorios.");
        }

        if (configuracion.getDiasAntes() < 0 || configuracion.getDiasAntes() > MAX_DIAS_ANTES) {
            throw new IllegalArgumentException(
                    "Los días de anticipación deben estar entre 0 y " + MAX_DIAS_ANTES + ".");
        }
        if (configuracion.getVehiculo() == null || configuracion.getVehiculo().getId() == null) {
            throw new IllegalArgumentException("Debes indicar el vehículo (vehiculo.id).");
        }

        // El JSON solo trae el id del vehículo: buscamos el vehículo real en la BD
        Long vehiculoId = configuracion.getVehiculo().getId();
        Vehiculo vehiculo = vehiculoRepository.findById(vehiculoId)
                .orElseThrow(() -> new IllegalArgumentException("No existe un vehículo con id " + vehiculoId + "."));

        // Esto NO es un dato inválido sino un conflicto con algo que ya existe (el controlador lo
        // convierte en 409, igual que la patente duplicada).
        if (configuracionAlertaRepository.existsByVehiculoIdAndCorreoAndDiasAntes(
                vehiculoId, correo, configuracion.getDiasAntes())) {
            throw new IllegalStateException("Ya existe una alerta para ese correo con esa anticipación en este vehículo.");
        }

        configuracion.setCorreo(correo);
        configuracion.setVehiculo(vehiculo);
        configuracion.setId(null); // Siempre se crea una nueva, aunque alguien mande un id en el JSON
        return configuracionAlertaRepository.save(configuracion);
    }

    // Quitar una alerta programada
    public void eliminarConfiguracion(Long id) {
        if (!configuracionAlertaRepository.existsById(id)) {
            throw new IllegalArgumentException("No existe una configuración de alerta con id " + id + ".");
        }
        configuracionAlertaRepository.deleteById(id);
    }

    // Revisión simple: una sola arroba, algo antes, y un punto con algo antes y después en el dominio.
    // Es simple a propósito: la prueba real de que un correo existe es que Resend logre entregarlo.
    private boolean tieneFormatoDeCorreo(String correo) {
        int arroba = correo.indexOf('@');
        int ultimoPunto = correo.lastIndexOf('.');
        return arroba > 0
                && correo.indexOf('@', arroba + 1) == -1
                && ultimoPunto > arroba + 1
                && ultimoPunto < correo.length() - 1
                && !correo.contains(" ");
    }
}