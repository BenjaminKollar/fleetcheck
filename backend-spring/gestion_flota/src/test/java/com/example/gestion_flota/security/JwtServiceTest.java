package com.example.gestion_flota.security;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.ArrayList;

import static org.junit.jupiter.api.Assertions.*;

public class JwtServiceTest {

    private JwtService jwtService;
    private UserDetails userDetails;

    @BeforeEach
    void setUp() {
        jwtService = new JwtService();
        // Inyectamos manualmente la clave secreta (simula el @Value de application.properties)
        ReflectionTestUtils.setField(jwtService, "secretKey", "404E635266556A586E3272357538782F413F4428472B4B6250645367566B5970");

        userDetails = new User("admin@fleetcheck.com", "password", new ArrayList<>());
    }

    @Test
    void generarYExtraerToken() {
        // Genera un token
        String token = jwtService.generateToken(userDetails);
        assertNotNull(token);

        // Extrae el username
        String username = jwtService.extractUsername(token);
        assertEquals("admin@fleetcheck.com", username);
    }

    @Test
    void validarTokenExitoso() {
        String token = jwtService.generateToken(userDetails);
        assertTrue(jwtService.isTokenValid(token, userDetails));
    }

    @Test
    void validarTokenConUsuarioIncorrecto() {
        String token = jwtService.generateToken(userDetails);
        UserDetails otroUsuario = new User("otro@fleetcheck.com", "password", new ArrayList<>());
        assertFalse(jwtService.isTokenValid(token, otroUsuario));
    }
}
