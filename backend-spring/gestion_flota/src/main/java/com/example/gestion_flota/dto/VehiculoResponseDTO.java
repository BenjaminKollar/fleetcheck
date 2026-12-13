package com.example.gestion_flota.dto;

import com.example.gestion_flota.entity.Vehiculo;

public class VehiculoResponseDTO {
    private Long id;
    private String patente;
    private String tipo;
    private String responsable;
    private Long empresaId; // Solo el ID, no la entidad completa

    public VehiculoResponseDTO() {}

    public VehiculoResponseDTO(Vehiculo vehiculo) {
        this.id = vehiculo.getId();
        this.patente = vehiculo.getPatente();
        this.tipo = vehiculo.getTipo();
        this.responsable = vehiculo.getResponsable();
        if (vehiculo.getEmpresa() != null) {
            this.empresaId = vehiculo.getEmpresa().getId();
        }
    }

    // Getters y Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getPatente() { return patente; }
    public void setPatente(String patente) { this.patente = patente; }
    public String getTipo() { return tipo; }
    public void setTipo(String tipo) { this.tipo = tipo; }
    public String getResponsable() { return responsable; }
    public void setResponsable(String responsable) { this.responsable = responsable; }
    public Long getEmpresaId() { return empresaId; }
    public void setEmpresaId(Long empresaId) { this.empresaId = empresaId; }
}