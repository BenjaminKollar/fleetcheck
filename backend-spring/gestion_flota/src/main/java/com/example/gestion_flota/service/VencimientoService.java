package com.example.gestion_flota.service;

import com.example.gestion_flota.entity.Vehiculo;
import com.example.gestion_flota.entity.Vencimiento;
import com.example.gestion_flota.repository.VehiculoRepository;
import com.example.gestion_flota.repository.VencimientoRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class VencimientoService {

    private final VencimientoRepository vencimientoRepository;
    private final VehiculoRepository vehiculoRepository;

    public VencimientoService(VencimientoRepository vencimientoRepository,
                              VehiculoRepository vehiculoRepository) {
        this.vencimientoRepository = vencimientoRepository;
        this.vehiculoRepository = vehiculoRepository;
    }

    // Listar todos los vencimientos
    public List<Vencimiento> obtenerTodos() {
        return vencimientoRepository.findAll();
    }

    // Listar los vencimientos de un vehículo en particular
    public List<Vencimiento> obtenerPorVehiculo(Long vehiculoId) {
        return vencimientoRepository.findByVehiculoId(vehiculoId);
    }

    // Registrar un vencimiento validando los datos antes de guardar
    public Vencimiento registrarVencimiento(Vencimiento vencimiento) {
        if (vencimiento.getTipo() == null) {
            throw new IllegalArgumentException("El tipo de vencimiento es obligatorio.");
        }
        if (vencimiento.getFechaVencimiento() == null) {
            throw new IllegalArgumentException("La fecha de vencimiento es obligatoria.");
        }
        if (vencimiento.getFechaUltimaRenovacion() != null
                && vencimiento.getFechaUltimaRenovacion().isAfter(vencimiento.getFechaVencimiento())) {
            throw new IllegalArgumentException("La fecha de última renovación no puede ser posterior al vencimiento.");
        }
        if (vencimiento.getVehiculo() == null || vencimiento.getVehiculo().getId() == null) {
            throw new IllegalArgumentException("Debes indicar el vehículo (vehiculo.id).");
        }

        // El JSON solo trae el id del vehículo: buscamos el vehículo real en la BD
        Long vehiculoId = vencimiento.getVehiculo().getId();
        Vehiculo vehiculo = vehiculoRepository.findById(vehiculoId)
                .orElseThrow(() -> new IllegalArgumentException("No existe un vehículo con id " + vehiculoId + "."));

        vencimiento.setVehiculo(vehiculo);
        vencimiento.setId(null); // Siempre se crea uno nuevo, aunque alguien mande un id en el JSON
        return vencimientoRepository.save(vencimiento);
    }
}