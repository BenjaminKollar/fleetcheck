package com.example.gestion_flota.dto;

public record DashboardDTO(
        long totalVehiculos,
        long vigentes,
        long porVencer,
        long vencidos,
        long sinVencimientos
) {
}