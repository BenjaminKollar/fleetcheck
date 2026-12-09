package com.example.gestion_flota.entity;

// Estado de un vencimiento según cuántos días le quedan:
// VIGENTE (falta bastante), POR_VENCER (vence pronto), VENCIDO (la fecha ya pasó)
public enum EstadoVencimiento {
    VIGENTE,
    POR_VENCER,
    VENCIDO
}