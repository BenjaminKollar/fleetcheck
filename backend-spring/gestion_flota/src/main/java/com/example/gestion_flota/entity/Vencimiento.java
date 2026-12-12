package com.example.gestion_flota.entity;

import jakarta.persistence.*;

import java.time.LocalDate;
import java.time.ZoneId;
import java.time.temporal.ChronoUnit;

@Entity
@Table(name = "vencimientos")
public class Vencimiento {

    // Si faltan este número de días o menos, el vencimiento se considera "por vencer"
    public static final int DIAS_POR_VENCER = 30;

    // Zona horaria de Chile. Los servidores en la nube suelen usar hora UTC,
    // y sin esto "hoy" podría ser un día distinto al de Chile.
    private static final ZoneId ZONA_CHILE = ZoneId.of("America/Santiago");

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Se guarda como texto ("REVISION_TECNICA") y no como número, para que sea legible en la BD
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private TipoVencimiento tipo;

    @Column(name = "fecha_vencimiento", nullable = false)
    private LocalDate fechaVencimiento;

    @Column(name = "fecha_ultima_renovacion")
    private LocalDate fechaUltimaRenovacion;

    @Column(name = "alerta_enviada", nullable = false)
    private boolean alertaEnviada = false;
    
    private String observacion;

    // Muchos vencimientos pertenecen a UN vehículo (columna vehiculo_id en la tabla)
    @ManyToOne(optional = false)
    @JoinColumn(name = "vehiculo_id", nullable = false)
    private Vehiculo vehiculo;

    // Constructor vacío obligatorio para Spring Boot
    public Vencimiento() {
    }

    // --- Lógica del diagrama de clases: diasRestantes() y estado() ---

    // Días que faltan desde "hoy" hasta el vencimiento. Negativo si ya venció.
    // Recibe "hoy" como parámetro para poder probarlo con fechas fijas en los tests.
    public int diasRestantes(LocalDate hoy) {
        return (int) ChronoUnit.DAYS.between(hoy, fechaVencimiento);
    }

    public EstadoVencimiento estado(LocalDate hoy) {
        int dias = diasRestantes(hoy);
        if (dias < 0) {
            return EstadoVencimiento.VENCIDO;
        }
        if (dias <= DIAS_POR_VENCER) {
            return EstadoVencimiento.POR_VENCER;
        }
        return EstadoVencimiento.VIGENTE;
    }

    // Versiones "de hoy real". Se llaman getX para que Spring las incluya
    // automáticamente en el JSON que devuelve la API (el dashboard las necesitará).
    public int getDiasRestantes() {
        return diasRestantes(LocalDate.now(ZONA_CHILE));
    }

    public EstadoVencimiento getEstado() {
        return estado(LocalDate.now(ZONA_CHILE));
    }

    public boolean isAlertaEnviada() {
        return alertaEnviada;
    }

    public void setAlertaEnviada(boolean alertaEnviada) {
        this.alertaEnviada = alertaEnviada;
    }

    // --- Getters y Setters ---
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public TipoVencimiento getTipo() { return tipo; }
    public void setTipo(TipoVencimiento tipo) { this.tipo = tipo; }

    public LocalDate getFechaVencimiento() { return fechaVencimiento; }
    public void setFechaVencimiento(LocalDate fechaVencimiento) { this.fechaVencimiento = fechaVencimiento; }

    public LocalDate getFechaUltimaRenovacion() { return fechaUltimaRenovacion; }
    public void setFechaUltimaRenovacion(LocalDate fechaUltimaRenovacion) { this.fechaUltimaRenovacion = fechaUltimaRenovacion; }

    public String getObservacion() { return observacion; }
    public void setObservacion(String observacion) { this.observacion = observacion; }

    public Vehiculo getVehiculo() { return vehiculo; }
    public void setVehiculo(Vehiculo vehiculo) { this.vehiculo = vehiculo; }
}