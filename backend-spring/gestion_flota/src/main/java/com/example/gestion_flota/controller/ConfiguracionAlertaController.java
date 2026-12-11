package com.example.gestion_flota.controller;

import com.example.gestion_flota.entity.ConfiguracionAlerta;
import com.example.gestion_flota.service.ConfiguracionAlertaService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/alertas")
public class ConfiguracionAlertaController {

    private final ConfiguracionAlertaService configuracionAlertaService;

    public ConfiguracionAlertaController(ConfiguracionAlertaService configuracionAlertaService) {
        this.configuracionAlertaService = configuracionAlertaService;
    }

    // GET: /api/alertas/vehiculo/1 (Ver las alertas programadas de un vehículo)
    @GetMapping("/vehiculo/{vehiculoId}")
    public ResponseEntity<List<ConfiguracionAlerta>> listarPorVehiculo(@PathVariable Long vehiculoId) {
        return ResponseEntity.ok(configuracionAlertaService.obtenerPorVehiculo(vehiculoId));
    }

    // POST: /api/alertas (Programar una alerta nueva)
    @PostMapping
    public ResponseEntity<?> crearConfiguracion(@RequestBody ConfiguracionAlerta configuracion) {
        try {
            ConfiguracionAlerta nueva = configuracionAlertaService.crearConfiguracion(configuracion);
            return new ResponseEntity<>(nueva, HttpStatus.CREATED);
        } catch (IllegalArgumentException e) {
            // Datos faltantes o inválidos, o vehículo inexistente
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(e.getMessage());
        } catch (IllegalStateException e) {
            // La alerta ya estaba programada
            return ResponseEntity.status(HttpStatus.CONFLICT).body(e.getMessage());
        }
    }

    // DELETE: /api/alertas/1 (Quitar una alerta programada)
    @DeleteMapping("/{id}")
    public ResponseEntity<?> eliminarConfiguracion(@PathVariable Long id) {
        try {
            configuracionAlertaService.eliminarConfiguracion(id);
            return ResponseEntity.noContent().build();
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(e.getMessage());
        }
    }
}