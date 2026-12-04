package com.example.gestion_flota.entity;

import jakarta.persistence.*;

import java.time.LocalDate;

@Entity
@Table(name = "mantenciones")
public class Mantencion {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Qué es lo que vence: "Revisión técnica", "Permiso de circulación", "Mantención 10.000 km", etc.
    @Column(nullable = false)
    private String tipo;

    // Fecha límite. LocalDate guarda solo día/mes/año (sin hora). En JSON se escribe "2026-12-31".
    @Column(name = "fecha_vencimiento", nullable = false)
    private LocalDate fechaVencimiento;

    // A quién se le enviará el correo de aviso antes del vencimiento
    @Column(name = "correo_responsable")
    private String correoResponsable;

    // Relación: muchas mantenciones pertenecen a UN vehículo.
    // En la tabla se crea una columna "vehiculo_id" que apunta al id del vehículo.
    @ManyToOne(optional = false)
    @JoinColumn(name = "vehiculo_id", nullable = false)
    private Vehiculo vehiculo;

    // Constructor vacío obligatorio para Spring Boot
    public Mantencion() {
    }

    // --- Getters y Setters ---
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getTipo() { return tipo; }
    public void setTipo(String tipo) { this.tipo = tipo; }

    public LocalDate getFechaVencimiento() { return fechaVencimiento; }
    public void setFechaVencimiento(LocalDate fechaVencimiento) { this.fechaVencimiento = fechaVencimiento; }

    public String getCorreoResponsable() { return correoResponsable; }
    public void setCorreoResponsable(String correoResponsable) { this.correoResponsable = correoResponsable; }

    public Vehiculo getVehiculo() { return vehiculo; }
    public void setVehiculo(Vehiculo vehiculo) { this.vehiculo = vehiculo; }
}