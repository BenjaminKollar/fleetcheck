package com.example.gestion_flota.service;

import com.example.gestion_flota.entity.Mantencion;
import com.example.gestion_flota.entity.Vehiculo;
import com.example.gestion_flota.repository.MantencionRepository;
import com.example.gestion_flota.repository.VehiculoRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class MantencionService {

    private final MantencionRepository mantencionRepository;
    private final VehiculoRepository vehiculoRepository;

    public MantencionService(MantencionRepository mantencionRepository,
                             VehiculoRepository vehiculoRepository) {
        this.mantencionRepository = mantencionRepository;
        this.vehiculoRepository = vehiculoRepository;
    }

    // Listar todas las mantenciones
    public List<Mantencion> obtenerTodas() {
        return mantencionRepository.findAll();
    }

    // Listar las mantenciones de un vehículo en particular
    public List<Mantencion> obtenerPorVehiculo(Long vehiculoId) {
        return mantencionRepository.findByVehiculoId(vehiculoId);
    }

    // Registrar una mantención validando que los datos obligatorios vengan y que el vehículo exista
    public Mantencion registrarMantencion(Mantencion mantencion) {
        if (mantencion.getTipo() == null || mantencion.getTipo().isBlank()) {
            throw new IllegalArgumentException("El tipo de mantención es obligatorio.");
        }
        if (mantencion.getFechaVencimiento() == null) {
            throw new IllegalArgumentException("La fecha de vencimiento es obligatoria.");
        }
        if (mantencion.getVehiculo() == null || mantencion.getVehiculo().getId() == null) {
            throw new IllegalArgumentException("Debes indicar el vehículo (vehiculo.id).");
        }

        // Buscamos el vehículo real en la BD (el que llega en el JSON solo trae el id)
        Long vehiculoId = mantencion.getVehiculo().getId();
        Vehiculo vehiculo = vehiculoRepository.findById(vehiculoId)
                .orElseThrow(() -> new IllegalArgumentException("No existe un vehículo con id " + vehiculoId + "."));

        mantencion.setVehiculo(vehiculo);
        mantencion.setId(null); // Siempre se crea una nueva, aunque alguien mande un id en el JSON
        return mantencionRepository.save(mantencion);
    }
}