package com.example.gestion_flota;

import com.example.gestion_flota.service.AuthService;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

public class AuthServiceTest {

    private final AuthService authService = new AuthService();

    @Test
    public void testLoginExitoso() {
        // Prueba 1: Credenciales correctas
        boolean resultado = authService.validarCredenciales("admin@fleetcheck.cl", "admin123");
        assertTrue(resultado, "El login debería ser exitoso con las credenciales correctas");
    }

    @Test
    public void testLoginFallido() {
        // Prueba 2: Contraseña incorrecta
        boolean resultado = authService.validarCredenciales("admin@fleetcheck.cl", "clave_mala");
        assertFalse(resultado, "El login debería fallar con una contraseña incorrecta");
    }
}