package com.example.gestion_flota.controller;

import com.example.gestion_flota.entity.Empresa;
import com.example.gestion_flota.service.EmpresaService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/empresas")
@CrossOrigin(origins = "*")
public class EmpresaController {

    private final EmpresaService empresaService;

    public EmpresaController(EmpresaService empresaService) {
        this.empresaService = empresaService;
    }

    @GetMapping
    public ResponseEntity<List<Empresa>> listarEmpresas() {
        return ResponseEntity.ok(
                empresaService.obtenerTodas());
    }

    @PostMapping
    public ResponseEntity<?> crearEmpresa(
            @RequestBody Empresa empresa) {

        if (empresa == null
                || empresa.getNombre() == null
                || empresa.getNombre().isBlank()) {

            return ResponseEntity.badRequest()
                    .body("El nombre es obligatorio.");
        }

        try {
            return ResponseEntity.status(HttpStatus.CREATED)
                    .body(empresaService.registrarEmpresa(empresa));

        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.CONFLICT)
                    .body(e.getMessage());
        }
    }
}