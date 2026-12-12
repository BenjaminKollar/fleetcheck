package com.example.gestion_flota.controller;

import com.example.gestion_flota.entity.Vencimiento;
import com.example.gestion_flota.service.VencimientoService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/vencimientos")
@CrossOrigin(origins = "*") // Permite el consumo posterior desde el frontend en Vue.js
public class VencimientoController {

    private final VencimientoService vencimientoService;

    public VencimientoController(VencimientoService vencimientoService) {
        this.vencimientoService = vencimientoService;
    }

    // GET: /api/vencimientos (Listar todos)
    @GetMapping
    public ResponseEntity<List<Vencimiento>> listarVencimientos() {
        return ResponseEntity.ok(vencimientoService.obtenerTodos());
    }

    // GET: /api/vencimientos/vehiculo/1 (Listar los de un vehículo)
    @GetMapping("/vehiculo/{vehiculoId}")
    public ResponseEntity<List<Vencimiento>> listarPorVehiculo(@PathVariable Long vehiculoId) {
        return ResponseEntity.ok(vencimientoService.obtenerPorVehiculo(vehiculoId));
    }

    // POST: /api/vencimientos (Registrar uno nuevo)
    @PostMapping
    public ResponseEntity<?> crearVencimiento(@RequestBody Vencimiento vencimiento) {
        try {
            Vencimiento nuevo = vencimientoService.registrarVencimiento(vencimiento);
            return new ResponseEntity<>(nuevo, HttpStatus.CREATED);
        } catch (IllegalArgumentException e) {
            // Datos faltantes o inválidos, o vehículo inexistente
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(e.getMessage());
        }
    }
}