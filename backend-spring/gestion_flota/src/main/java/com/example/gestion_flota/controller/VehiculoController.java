package com.example.gestion_flota.controller;

import com.example.gestion_flota.dto.VehiculoResponseDTO;
import com.example.gestion_flota.entity.EstadoVencimiento;
import com.example.gestion_flota.entity.Vehiculo;
import com.example.gestion_flota.service.VehiculoService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/vehiculos")
public class VehiculoController {

    private final VehiculoService vehiculoService;

    public VehiculoController(VehiculoService vehiculoService) {
        this.vehiculoService = vehiculoService;
    }

    @GetMapping
    public ResponseEntity<List<VehiculoResponseDTO>> listarVehiculos() {
        List<VehiculoResponseDTO> dtos = vehiculoService.obtenerTodos().stream()
                .map(VehiculoResponseDTO::new)
                .collect(Collectors.toList());
        return ResponseEntity.ok(dtos);
    }

    @PostMapping
    public ResponseEntity<?> crearVehiculo(@RequestBody Vehiculo vehiculo) {
        if (!datosValidos(vehiculo)) {
            return ResponseEntity.badRequest().body("La patente y el tipo son obligatorios.");
        }
        vehiculo.setId(null);
        try {
            Vehiculo nuevo = vehiculoService.registrarVehiculo(vehiculo);
            return new ResponseEntity<>(new VehiculoResponseDTO(nuevo), HttpStatus.CREATED);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.CONFLICT).body(e.getMessage());
        }
    }

    @GetMapping("/{id}")
    public ResponseEntity<VehiculoResponseDTO> obtenerVehiculo(@PathVariable Long id) {
        return vehiculoService.obtenerPorId(id)
                .map(v -> new VehiculoResponseDTO(v))
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> modificarVehiculo(@PathVariable Long id, @RequestBody Vehiculo datos) {
        if (!datosValidos(datos)) {
            return ResponseEntity.badRequest().body("La patente y el tipo son obligatorios.");
        }
        try {
            return vehiculoService.modificarVehiculo(id, datos)
                    .<ResponseEntity<?>>map(v -> ResponseEntity.ok(new VehiculoResponseDTO(v)))
                    .orElseGet(() -> ResponseEntity.notFound().build());
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.CONFLICT).body(e.getMessage());
        }
    }

    @GetMapping("/buscar")
    public ResponseEntity<List<VehiculoResponseDTO>> buscarVehiculos(
            @RequestParam(name = "patente", required = false) String patente,
            @RequestParam(name = "empresaId", required = false) Long empresaId,
            @RequestParam(name = "estado", required = false) EstadoVencimiento estado) {
        List<VehiculoResponseDTO> dtos = vehiculoService.buscarVehiculos(patente, empresaId, estado)
                .stream().map(VehiculoResponseDTO::new).collect(Collectors.toList());
        return ResponseEntity.ok(dtos);
    }

    private boolean datosValidos(Vehiculo vehiculo) {
        return vehiculo != null
                && vehiculo.getPatente() != null && !vehiculo.getPatente().isBlank()
                && vehiculo.getTipo() != null && !vehiculo.getTipo().isBlank();
    }
}