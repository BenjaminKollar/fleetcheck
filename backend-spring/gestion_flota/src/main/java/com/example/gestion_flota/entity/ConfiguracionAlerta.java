package com.example.gestion_flota.entity;

import jakarta.persistence.*;

// Una fila significa: "avisar a ESTE correo, X días antes de cualquier
// vencimiento de ESTE vehículo".
@Entity
@Table(name = "configuraciones_alerta",
        // Evita guardar dos veces lo mismo (mismo vehículo, correo y días),
        // porque eso mandaría el mismo correo duplicado.
        uniqueConstraints = @UniqueConstraint(columnNames = {"vehiculo_id", "correo", "dias_antes"}))
public class ConfiguracionAlerta {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String correo;

    @Column(name = "dias_antes", nullable = false)
    private Integer diasAntes;

    // Muchas configuraciones pertenecen a UN vehículo.
    @ManyToOne(optional = false)
    @JoinColumn(name = "vehiculo_id", nullable = false)
    private Vehiculo vehiculo;

    // Constructor vacío obligatorio para Spring Boot
    public ConfiguracionAlerta() {
    }

    // --- Getters y Setters ---
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getCorreo() { return correo; }
    public void setCorreo(String correo) { this.correo = correo; }

    public Integer getDiasAntes() { return diasAntes; }
    public void setDiasAntes(Integer diasAntes) { this.diasAntes = diasAntes; }

    public Vehiculo getVehiculo() { return vehiculo; }
    public void setVehiculo(Vehiculo vehiculo) { this.vehiculo = vehiculo; }
}