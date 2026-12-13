package com.example.gestion_flota.controller;

import com.example.gestion_flota.dto.AuthRequest;
import com.example.gestion_flota.dto.AuthResponse;
import com.example.gestion_flota.service.AuthService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/login")
    public AuthResponse login(@RequestBody AuthRequest request) {
        String jwt = authService.login(request);
        return new AuthResponse(jwt);
    }

    @PostMapping("/recuperar-password")
    public ResponseEntity<?> recuperarPassword(@RequestBody Map<String, String> request) {
        String email = request.get("email");
        if (email == null || email.isBlank()) {
            return ResponseEntity.badRequest().body(Map.of("error", "El correo es obligatorio"));
        }
        return ResponseEntity.ok(Map.of("mensaje", "Se ha enviado un enlace de recuperación a: " + email));
    }
}