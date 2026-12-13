package com.example.gestion_flota.dto;

import com.example.gestion_flota.entity.Empresa;

public class EmpresaResponseDTO {
    private Long id;
    private String nombre;

    public EmpresaResponseDTO() {}

    public EmpresaResponseDTO(Empresa empresa) {
        this.id = empresa.getId();
        this.nombre = empresa.getNombre();
    }

    // Getters y Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }
}