package com.example.gestion_flota.service;

import com.example.gestion_flota.entity.Vehiculo;
import com.example.gestion_flota.repository.VehiculoRepository;
import org.springframework.stereotype.Service;
import com.example.gestion_flota.entity.EstadoVencimiento;
import com.example.gestion_flota.entity.Vencimiento;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.List;
import java.util.Optional;
import com.example.gestion_flota.entity.Empresa;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;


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

        vehiculo.setEmpresa(validarEmpresa(vehiculo.getEmpresa()));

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

            if (datos.getEmpresa() != null) {
                vehiculo.setEmpresa(validarEmpresa(datos.getEmpresa()));
            }

            vehiculo.setPatente(datos.getPatente());
            vehiculo.setTipo(datos.getTipo());
            vehiculo.setResponsable(datos.getResponsable());

            return vehiculoRepository.save(vehiculo);
        });
    }

    public List<Vehiculo> buscarPorPatente(String patente) {
        if (patente == null || patente.isBlank()) {
            return vehiculoRepository.findAll();
        }

        return vehiculoRepository
                .findByPatenteContainingIgnoreCase(patente.trim());
    }
    public List<Vehiculo> buscarVehiculos(
            String patente,
            Long empresaId,
            EstadoVencimiento estado) {

        if (empresaId == null && estado == null) {
            return buscarPorPatente(patente);
        }

        String texto = patente == null ? "" : patente.trim();

        String estadoFiltro = estado == null ? "" : estado.name();

        LocalDate hoy = LocalDate.now(
                ZoneId.of("America/Santiago"));

        LocalDate limite = hoy.plusDays(
                Vencimiento.DIAS_POR_VENCER);

        return vehiculoRepository.buscarConFiltros(
                texto, empresaId, estadoFiltro, hoy, limite);
    }
    private Empresa validarEmpresa(Empresa empresa) {
        if (empresa == null) {
            return null;
        }

        if (empresa.getId() == null) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Debe indicar el ID de la empresa.");
        }

        return vehiculoRepository.buscarEmpresaPorId(empresa.getId())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.BAD_REQUEST,
                        "La empresa no existe."));
    }
}