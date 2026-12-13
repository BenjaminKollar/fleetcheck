package com.example.gestion_flota.controller;

import com.example.gestion_flota.entity.Vehiculo;
import com.example.gestion_flota.service.VehiculoService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import com.example.gestion_flota.entity.EstadoVencimiento;

import java.util.List;

@RestController
@RequestMapping("/api/vehiculos")
@CrossOrigin(origins = "*") // Permite el consumo posterior desde el frontend en Vue.js
public class VehiculoController {

    private final VehiculoService vehiculoService;

    public VehiculoController(VehiculoService vehiculoService) {
        this.vehiculoService = vehiculoService;
    }

    @GetMapping
    public ResponseEntity<List<Vehiculo>> listarVehiculos() {
        return ResponseEntity.ok(vehiculoService.obtenerTodos());
    }

    @PostMapping
    public ResponseEntity<?> crearVehiculo(@RequestBody Vehiculo vehiculo) {

        if (!datosValidos(vehiculo)) {
            return ResponseEntity.badRequest()
                    .body("La patente y el tipo son obligatorios.");
        }

        vehiculo.setId(null);

        try {
            Vehiculo nuevoVehiculo = vehiculoService.registrarVehiculo(vehiculo);
            return new ResponseEntity<>(nuevoVehiculo, HttpStatus.CREATED);

        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.CONFLICT)
                    .body(e.getMessage());
        }
    }

    @GetMapping("/{id}")
    public ResponseEntity<Vehiculo> obtenerVehiculo(@PathVariable Long id) {
        return vehiculoService.obtenerPorId(id)
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> modificarVehiculo(
            @PathVariable Long id, @RequestBody Vehiculo datos) {

        if (!datosValidos(datos)) {
            return ResponseEntity.badRequest()
                    .body("La patente y el tipo son obligatorios.");
        }

        try {
            return vehiculoService.modificarVehiculo(id, datos)
                    .<ResponseEntity<?>>map(ResponseEntity::ok)
                    .orElseGet(() -> ResponseEntity.notFound().build());

        } catch (IllegalArgumentException e) {
            // Manejo de conflicto por patente duplicada
            return ResponseEntity.status(HttpStatus.CONFLICT).body(e.getMessage());
        }
    }

    private boolean datosValidos(Vehiculo vehiculo) {
        return vehiculo != null
                && vehiculo.getPatente() != null
                && !vehiculo.getPatente().isBlank()
                && vehiculo.getTipo() != null
                && !vehiculo.getTipo().isBlank();
    }

    @GetMapping("/buscar")
    public ResponseEntity<List<Vehiculo>> buscarVehiculos(
            @RequestParam(name = "patente", required = false)
            String patente,
            @RequestParam(name = "empresaId", required = false)
            Long empresaId,
            @RequestParam(name = "estado", required = false)
            EstadoVencimiento estado) {

        return ResponseEntity.ok(
                vehiculoService.buscarVehiculos(
                        patente, empresaId, estado));
    }
}
