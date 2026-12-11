package com.example.gestion_flota.service;

import com.example.gestion_flota.entity.Vehiculo;
import com.example.gestion_flota.repository.VehiculoRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class VehiculoService {

    private final VehiculoRepository vehiculoRepository;

    public VehiculoService(VehiculoRepository vehiculoRepository) {
        this.vehiculoRepository = vehiculoRepository;
    }

    public List<Vehiculo> obtenerTodos() {
        return vehiculoRepository.findAll();
    }

    public Vehiculo registrarVehiculo(Vehiculo vehiculo) {
        if (vehiculoRepository.existsByPatente(vehiculo.getPatente())) {
            throw new IllegalArgumentException(
                    "La patente " + vehiculo.getPatente()
                            + " ya está registrada en el sistema.");
        }

        return vehiculoRepository.save(vehiculo);
    }

    public Optional<Vehiculo> obtenerPorId(Long id) {
        return vehiculoRepository.findById(id);
    }

    public Optional<Vehiculo> modificarVehiculo(Long id, Vehiculo datos) {
        return vehiculoRepository.findById(id).map(vehiculo -> {

            if (vehiculoRepository.findByPatente(datos.getPatente())
                    .filter(v -> !v.getId().equals(id))
                    .isPresent()) {
                throw new IllegalArgumentException(
                        "La patente ya está registrada.");
            }

            vehiculo.setPatente(datos.getPatente());
            vehiculo.setTipo(datos.getTipo());
            vehiculo.setResponsable(datos.getResponsable());

            return vehiculoRepository.save(vehiculo);
        });
    }
}