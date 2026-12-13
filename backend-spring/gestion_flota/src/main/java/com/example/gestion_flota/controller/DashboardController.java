package com.example.gestion_flota.controller;

import com.example.gestion_flota.dto.DashboardDTO;
import com.example.gestion_flota.service.DashboardService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/dashboard")
public class DashboardController {

    private final DashboardService dashboardService;

    public DashboardController(DashboardService dashboardService) {
        this.dashboardService = dashboardService;
    }

    @GetMapping
    public ResponseEntity<DashboardDTO> obtenerResumen() {
        return ResponseEntity.ok(
                dashboardService.obtenerResumen());
    }
}