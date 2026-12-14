package com.example.gestion_flota.controller;

import com.example.gestion_flota.dto.EmpresaResponseDTO;
import com.example.gestion_flota.entity.Empresa;
import com.example.gestion_flota.service.EmpresaService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import com.example.gestion_flota.dto.EmpresaRequestDTO;
import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/empresas")
public class EmpresaController {

    private final EmpresaService empresaService;

    public EmpresaController(EmpresaService empresaService) {
        this.empresaService = empresaService;
    }

    @GetMapping
    public ResponseEntity<List<EmpresaResponseDTO>> listarEmpresas() {
        List<EmpresaResponseDTO> dtos = empresaService.obtenerTodas().stream()
                .map(EmpresaResponseDTO::new)
                .collect(Collectors.toList());
        return ResponseEntity.ok(dtos);
    }

    @PostMapping
    public ResponseEntity<?> crearEmpresa(@RequestBody EmpresaRequestDTO solicitud) {
        if (solicitud == null || solicitud.nombre() == null
                || solicitud.nombre().isBlank()) {
            return ResponseEntity.badRequest()
                    .body("El nombre es obligatorio.");
        }

        Empresa empresa = new Empresa();
        empresa.setNombre(solicitud.nombre());

        try {
            Empresa nueva = empresaService.registrarEmpresa(empresa);

            return ResponseEntity.status(HttpStatus.CREATED)
                    .body(new EmpresaResponseDTO(nueva));

        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.CONFLICT)
                    .body(e.getMessage());
        }
    }
}