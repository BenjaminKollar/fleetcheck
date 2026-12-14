package com.example.gestion_flota.service;

// "Enchufe" para mandar correos. El resto del sistema solo sabe que puede pedir
// "envía este mensaje a esta dirección"; no le importa QUIÉN lo envía.
// Hay dos versiones: CorreoEnConsola (por defecto) y ResendEnviadorCorreo (real).
public interface EnviadorCorreo {

    // Si el envío falla, debe lanzar una excepción (RuntimeException).
    // El evaluador la atrapa y deja el error registrado en la bitácora.
    void enviar(String destinatario, String asunto, String mensaje);
}