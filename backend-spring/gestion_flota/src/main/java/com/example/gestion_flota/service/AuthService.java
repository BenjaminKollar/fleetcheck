package com.example.gestion_flota.service;

import com.example.gestion_flota.dto.AuthRequest;
import com.example.gestion_flota.entity.Usuario;
import com.example.gestion_flota.repository.UsuarioRepository;
import com.example.gestion_flota.security.JwtService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Locale;
import java.util.UUID;

@Service
public class AuthService {

    private static final Logger log = LoggerFactory.getLogger(AuthService.class);
    private static final int HORAS_EXPIRACION_TOKEN = 1;
    private static final int LARGO_MINIMO_PASSWORD = 6;

    private final AuthenticationManager authenticationManager;
    private final UserDetailsService userDetailsService;
    private final JwtService jwtService;
    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;
    private final EnviadorCorreo enviadorCorreo;

    public AuthService(AuthenticationManager authenticationManager,
                       UserDetailsService userDetailsService,
                       JwtService jwtService,
                       UsuarioRepository usuarioRepository,
                       PasswordEncoder passwordEncoder,
                       EnviadorCorreo enviadorCorreo) {
        this.authenticationManager = authenticationManager;
        this.userDetailsService = userDetailsService;
        this.jwtService = jwtService;
        this.usuarioRepository = usuarioRepository;
        this.passwordEncoder = passwordEncoder;
        this.enviadorCorreo = enviadorCorreo;
    }

    public String login(AuthRequest request) {
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.getEmail(), request.getPassword())
        );
        final UserDetails userDetails = userDetailsService.loadUserByUsername(request.getEmail());
        return jwtService.generateToken(userDetails);
    }

    /**
     * Genera un token único con expiración de 1 hora, lo guarda en BD y envía el correo.
     * Si el correo no existe, no revela esa info (devuelve sin error).
     */
    @Transactional
    public void solicitarRecuperacion(String email) {
        if (email == null || email.isBlank()) {
            throw new IllegalArgumentException("El correo es obligatorio.");
        }
        String emailNormalizado = email.trim().toLowerCase(Locale.ROOT);

        Usuario usuario = usuarioRepository.findByEmail(emailNormalizado).orElse(null);
        if (usuario == null) {
            log.info("Solicitud de recuperación para correo no registrado: {}", emailNormalizado);
            return;
        }

        String token = UUID.randomUUID().toString();
        usuario.setResetToken(token);
        usuario.setResetTokenExpiracion(LocalDateTime.now().plusHours(HORAS_EXPIRACION_TOKEN));
        usuarioRepository.save(usuario);

        String asunto = "Recuperación de contraseña - FleetCheck";
        String mensaje = "Hola,\n\n"
                + "Has solicitado recuperar tu contraseña en FleetCheck.\n\n"
                + "Tu código de recuperación es:\n\n"
                + "    " + token + "\n\n"
                + "Este código expira en " + HORAS_EXPIRACION_TOKEN + " hora(s).\n\n"
                + "Para usarlo:\n"
                + "1. Ingresa a la pantalla de 'Cambiar contraseña'\n"
                + "2. Pega este código\n"
                + "3. Ingresa tu nueva contraseña\n\n"
                + "Si no solicitaste este cambio, ignora este correo.\n\n"
                + "Saludos,\nEquipo FleetCheck";

        try {
            enviadorCorreo.enviar(usuario.getEmail(), asunto, mensaje);
            log.info("Correo de recuperación enviado a {}", usuario.getEmail());
        } catch (RuntimeException e) {
            usuario.setResetToken(null);
            usuario.setResetTokenExpiracion(null);
            usuarioRepository.save(usuario);
            log.error("Error enviando correo de recuperación a {}: {}", usuario.getEmail(), e.getMessage());
            throw new IllegalStateException("No se pudo enviar el correo de recuperación. Inténtalo más tarde.");
        }
    }

    /**
     * Cambia la contraseña usando un token de recuperación válido y no expirado.
     */
    @Transactional
    public void cambiarPassword(String token, String nuevaPassword) {
        if (token == null || token.isBlank()) {
            throw new IllegalArgumentException("El código de recuperación es obligatorio.");
        }
        if (nuevaPassword == null || nuevaPassword.length() < LARGO_MINIMO_PASSWORD) {
            throw new IllegalArgumentException("La nueva contraseña debe tener al menos " + LARGO_MINIMO_PASSWORD + " caracteres.");
        }

        Usuario usuario = usuarioRepository.findByResetToken(token.trim())
                .orElseThrow(() -> new IllegalArgumentException("El código de recuperación es inválido o ya fue usado."));

        if (usuario.getResetTokenExpiracion() == null || usuario.getResetTokenExpiracion().isBefore(LocalDateTime.now())) {
            usuario.setResetToken(null);
            usuario.setResetTokenExpiracion(null);
            usuarioRepository.save(usuario);
            throw new IllegalArgumentException("El código de recuperación expiró. Solicita uno nuevo.");
        }

        usuario.setPassword(passwordEncoder.encode(nuevaPassword));
        usuario.setResetToken(null);
        usuario.setResetTokenExpiracion(null);
        usuarioRepository.save(usuario);
        log.info("Contraseña cambiada exitosamente para {}", usuario.getEmail());
    }
}