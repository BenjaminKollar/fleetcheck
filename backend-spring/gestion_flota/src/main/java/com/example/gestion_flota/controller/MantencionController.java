package com.example.gestion_flota.controller;

import com.example.gestion_flota.entity.Mantencion;
import com.example.gestion_flota.service.MantencionService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/mantenciones")
@CrossOrigin(origins = "*") // Permite el consumo posterior desde el frontend en Vue.js
public class MantencionController {

    private final MantencionService mantencionService;

    public MantencionController(MantencionService mantencionService) {
        this.mantencionService = mantencionService;
    }

    // GET: /api/mantenciones (Listar todas)
    @GetMapping
    public ResponseEntity<List<Mantencion>> listarMantenciones() {
        return ResponseEntity.ok(mantencionService.obtenerTodas());
    }

    // GET: /api/mantenciones/vehiculo/1 (Listar las de un vehículo)
    @GetMapping("/vehiculo/{vehiculoId}")
    public ResponseEntity<List<Mantencion>> listarPorVehiculo(@PathVariable Long vehiculoId) {
        return ResponseEntity.ok(mantencionService.obtenerPorVehiculo(vehiculoId));
    }

    // POST: /api/mantenciones (Registrar una nueva)
    @PostMapping
    public ResponseEntity<?> crearMantencion(@RequestBody Mantencion mantencion) {
        try {
            Mantencion nueva = mantencionService.registrarMantencion(mantencion);
            return new ResponseEntity<>(nueva, HttpStatus.CREATED);
        } catch (IllegalArgumentException e) {
            // Datos faltantes o vehículo inexistente
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(e.getMessage());
        }
    }
}