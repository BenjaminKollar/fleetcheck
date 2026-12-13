package com.example.gestion_flota.service;

import com.example.gestion_flota.dto.AuthRequest;
import com.example.gestion_flota.security.JwtService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class AuthServiceTest {

    @Mock
    private AuthenticationManager authenticationManager;

    @Mock
    private UserDetailsService userDetailsService;

    @Mock
    private JwtService jwtService;

    @InjectMocks
    private AuthService authService;

    @Test
    public void testLoginExitoso() {
        // 1. Preparamos los datos de entrada
        AuthRequest request = new AuthRequest();
        request.setEmail("admin@fleetcheck.com");
        request.setPassword("123456");

        // 2. Simulamos el comportamiento de las dependencias
        // Creamos un objeto User real en vez de un mock, para evitar problemas de stubbing
        UserDetails mockUser = new org.springframework.security.core.userdetails.User(
                "admin@fleetcheck.com", "password-falso", new java.util.ArrayList<>()
        );

        when(userDetailsService.loadUserByUsername("admin@fleetcheck.com")).thenReturn(mockUser);
        when(jwtService.generateToken(mockUser)).thenReturn("token-falso-de-prueba");

        // 3. Ejecutamos el método real
        String resultado = authService.login(request);

        // 4. Verificamos que devuelva el token correcto
        assertEquals("token-falso-de-prueba", resultado);
        verify(authenticationManager, times(1)).authenticate(any(UsernamePasswordAuthenticationToken.class));
        verify(userDetailsService, times(1)).loadUserByUsername("admin@fleetcheck.com");
        verify(jwtService, times(1)).generateToken(mockUser);
    }

    @Test
    public void testLoginFallido() {
        // 1. Preparamos los datos de entrada
        AuthRequest request = new AuthRequest();
        request.setEmail("admin@fleetcheck.com");
        request.setPassword("clave-mala");

        // 2. Simulamos que el AuthenticationManager lanza un error
        when(authenticationManager.authenticate(any(UsernamePasswordAuthenticationToken.class)))
                .thenThrow(new BadCredentialsException("Credenciales inválidas"));

        // 3. Ejecutamos y verificamos que lance la excepción
        assertThrows(BadCredentialsException.class, () -> {
            authService.login(request);
        });

        // 4. Verificamos que el JwtService NUNCA se llamó porque falló antes
        verify(jwtService, never()).generateToken(any());
    }
}