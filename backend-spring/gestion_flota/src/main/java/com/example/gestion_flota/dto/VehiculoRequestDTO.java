package com.example.gestion_flota.dto;

public record VehiculoRequestDTO(
        String patente,
        String tipo,
        String responsable,
        EmpresaReferencia empresa) {

    public record EmpresaReferencia(Long id) {
    }
}