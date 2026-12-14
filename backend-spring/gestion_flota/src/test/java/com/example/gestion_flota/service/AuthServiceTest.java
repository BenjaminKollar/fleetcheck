package com.example.gestion_flota.service;

import com.example.gestion_flota.dto.AuthRequest;
import com.example.gestion_flota.entity.Usuario;
import com.example.gestion_flota.repository.UsuarioRepository;
import com.example.gestion_flota.security.JwtService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class AuthServiceTest {

    @Mock private AuthenticationManager authenticationManager;
    @Mock private UserDetailsService userDetailsService;
    @Mock private JwtService jwtService;
    @Mock private UsuarioRepository usuarioRepository;
    @Mock private PasswordEncoder passwordEncoder;
    @Mock private EnviadorCorreo enviadorCorreo;

    @InjectMocks
    private AuthService authService;

    @Test
    public void testLoginExitoso() {
        AuthRequest request = new AuthRequest();
        request.setEmail("admin@fleetcheck.com");
        request.setPassword("123456");

        UserDetails mockUser = new User("admin@fleetcheck.com", "password-falso", new ArrayList<>());
        when(userDetailsService.loadUserByUsername("admin@fleetcheck.com")).thenReturn(mockUser);
        when(jwtService.generateToken(mockUser)).thenReturn("token-falso-de-prueba");

        String resultado = authService.login(request);

        assertEquals("token-falso-de-prueba", resultado);
        verify(authenticationManager, times(1)).authenticate(any(UsernamePasswordAuthenticationToken.class));
    }

    @Test
    public void testLoginFallido() {
        AuthRequest request = new AuthRequest();
        request.setEmail("admin@fleetcheck.com");
        request.setPassword("clave-mala");

        when(authenticationManager.authenticate(any(UsernamePasswordAuthenticationToken.class)))
                .thenThrow(new BadCredentialsException("Credenciales inválidas"));

        assertThrows(BadCredentialsException.class, () -> authService.login(request));
        verify(jwtService, never()).generateToken(any());
    }

    @Test
    public void testSolicitarRecuperacionExitoso() {
        Usuario usuario = new Usuario();
        usuario.setId(1L);
        usuario.setEmail("admin@fleetcheck.com");
        usuario.setPassword("hashed");

        when(usuarioRepository.findByEmail("admin@fleetcheck.com")).thenReturn(Optional.of(usuario));
        when(usuarioRepository.save(any(Usuario.class))).thenAnswer(inv -> inv.getArgument(0));

        authService.solicitarRecuperacion("admin@fleetcheck.com");

        verify(enviadorCorreo, times(1)).enviar(eq("admin@fleetcheck.com"), anyString(), anyString());
        assertNotNull(usuario.getResetToken());
        assertNotNull(usuario.getResetTokenExpiracion());
    }

    @Test
    public void testSolicitarRecuperacionCorreoInexistente() {
        when(usuarioRepository.findByEmail("noexiste@test.com")).thenReturn(Optional.empty());

        authService.solicitarRecuperacion("noexiste@test.com");

        verify(enviadorCorreo, never()).enviar(anyString(), anyString(), anyString());
    }

    @Test
    public void testCambiarPasswordExitoso() {
        Usuario usuario = new Usuario();
        usuario.setId(1L);
        usuario.setEmail("admin@fleetcheck.com");
        usuario.setResetToken("token-valido");
        usuario.setResetTokenExpiracion(LocalDateTime.now().plusHours(1));

        when(usuarioRepository.findByResetToken("token-valido")).thenReturn(Optional.of(usuario));
        when(passwordEncoder.encode("nuevaClave123")).thenReturn("hash-nuevo");
        when(usuarioRepository.save(any(Usuario.class))).thenAnswer(inv -> inv.getArgument(0));

        authService.cambiarPassword("token-valido", "nuevaClave123");

        verify(passwordEncoder, times(1)).encode("nuevaClave123");
        assertNull(usuario.getResetToken());
        assertNull(usuario.getResetTokenExpiracion());
    }

    @Test
    public void testCambiarPasswordTokenInvalido() {
        when(usuarioRepository.findByResetToken("token-falso")).thenReturn(Optional.empty());

        assertThrows(IllegalArgumentException.class,
                () -> authService.cambiarPassword("token-falso", "nuevaClave123"));
    }

    @Test
    public void testCambiarPasswordTokenExpirado() {
        Usuario usuario = new Usuario();
        usuario.setEmail("admin@fleetcheck.com");
        usuario.setResetToken("token-expirado");
        usuario.setResetTokenExpiracion(LocalDateTime.now().minusHours(1));

        when(usuarioRepository.findByResetToken("token-expirado")).thenReturn(Optional.of(usuario));
        when(usuarioRepository.save(any(Usuario.class))).thenAnswer(inv -> inv.getArgument(0));

        assertThrows(IllegalArgumentException.class,
                () -> authService.cambiarPassword("token-expirado", "nuevaClave123"));
    }
}