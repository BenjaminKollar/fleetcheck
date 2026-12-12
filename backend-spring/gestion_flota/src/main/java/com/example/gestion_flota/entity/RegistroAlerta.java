package com.example.gestion_flota.entity;

import jakarta.persistence.*;

import java.time.LocalDate;
import java.time.LocalDateTime;

// Bitácora de alertas: una fila por cada intento de enviar un correo de aviso.
// Sirve para (1) no mandar dos veces el mismo aviso y (2) dejar constancia de
// quién recibió qué y cuándo, y de los errores de envío.
@Entity
@Table(name = "registros_alerta")
public class RegistroAlerta {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "vencimiento_id", nullable = false)
    private Vencimiento vencimiento;

    // Se guardan COPIAS del correo y los días, no una referencia a ConfiguracionAlerta:
    // así el registro sigue siendo válido aunque después alguien borre esa configuración.
    @Column(nullable = false)
    private String correo;

    @Column(name = "dias_antes", nullable = false)
    private int diasAntes;

    // Fecha de vencimiento que tenía el trámite cuando se mandó el aviso. Si el trámite
    // se renueva (la fecha cambia), los avisos del nuevo período no quedan bloqueados
    // por los del período anterior.
    @Column(name = "fecha_vencimiento_alertada", nullable = false)
    private LocalDate fechaVencimientoAlertada;

    @Column(name = "fecha_envio", nullable = false)
    private LocalDateTime fechaEnvio;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private EstadoEnvio estado;

    // Si el envío falló, aquí queda el motivo
    @Column(length = 500)
    private String detalle;

    // Constructor vacío obligatorio para Spring Boot
    public RegistroAlerta() {
    }

    // --- Getters y Setters ---
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Vencimiento getVencimiento() { return vencimiento; }
    public void setVencimiento(Vencimiento vencimiento) { this.vencimiento = vencimiento; }

    public String getCorreo() { return correo; }
    public void setCorreo(String correo) { this.correo = correo; }

    public int getDiasAntes() { return diasAntes; }
    public void setDiasAntes(int diasAntes) { this.diasAntes = diasAntes; }

    public LocalDate getFechaVencimientoAlertada() { return fechaVencimientoAlertada; }
    public void setFechaVencimientoAlertada(LocalDate fechaVencimientoAlertada) { this.fechaVencimientoAlertada = fechaVencimientoAlertada; }

    public LocalDateTime getFechaEnvio() { return fechaEnvio; }
    public void setFechaEnvio(LocalDateTime fechaEnvio) { this.fechaEnvio = fechaEnvio; }

    public EstadoEnvio getEstado() { return estado; }
    public void setEstado(EstadoEnvio estado) { this.estado = estado; }

    public String getDetalle() { return detalle; }
    public void setDetalle(String detalle) { this.detalle = detalle; }
}