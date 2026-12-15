package com.example.gestion_flota.controller;

import com.example.gestion_flota.entity.Usuario;
import com.example.gestion_flota.repository.UsuarioRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
public class AuthControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private UsuarioRepository usuarioRepository;

    @Test
    public void testLoginExitoso() throws Exception {
        String loginJson = "{\"email\":\"admin@fleetcheck.com\",\"password\":\"123456\"}";
        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(loginJson))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.token").exists());
    }

    @Test
    public void testLoginFallido() throws Exception {
        String loginJson = "{\"email\":\"admin@fleetcheck.com\",\"password\":\"clave_incorrecta\"}";
        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(loginJson))
                .andExpect(status().isUnauthorized());
    }

    @Test
    public void testRecuperarPasswordExitoso() throws Exception {
        String requestJson = "{\"email\":\"admin@fleetcheck.com\"}";
        mockMvc.perform(post("/api/auth/recuperar-password")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestJson))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.mensaje").exists());

        Usuario admin = usuarioRepository.findByEmail("admin@fleetcheck.com").orElseThrow();
        assertNotNull(admin.getResetToken());
        assertNotNull(admin.getResetTokenExpiracion());
    }

    @Test
    public void testRecuperarPasswordCorreoVacio() throws Exception {
        String requestJson = "{\"email\":\"\"}";
        mockMvc.perform(post("/api/auth/recuperar-password")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestJson))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("El correo es obligatorio."));
    }

    @Test
    public void testRecuperarPasswordCorreoInexistente() throws Exception {
        String requestJson = "{\"email\":\"noexiste@test.com\"}";
        mockMvc.perform(post("/api/auth/recuperar-password")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestJson))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.mensaje").exists());
    }

    @Test
    public void testCambiarPasswordExitoso() throws Exception {
        mockMvc.perform(post("/api/auth/recuperar-password")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"email\":\"admin@fleetcheck.com\"}"))
                .andExpect(status().isOk());

        Usuario admin = usuarioRepository.findByEmail("admin@fleetcheck.com").orElseThrow();
        String token = admin.getResetToken();
        assertNotNull(token);

        String requestJson = "{\"token\":\"" + token + "\",\"nuevaPassword\":\"nuevaClave123\"}";
        mockMvc.perform(post("/api/auth/cambiar-password")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestJson))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.mensaje").value("Contraseña actualizada correctamente."));

        Usuario adminActualizado = usuarioRepository.findByEmail("admin@fleetcheck.com").orElseThrow();
        assertNull(adminActualizado.getResetToken());
        assertNull(adminActualizado.getResetTokenExpiracion());
    }

    @Test
    public void testCambiarPasswordTokenInvalido() throws Exception {
        String requestJson = "{\"token\":\"token-falso\",\"nuevaPassword\":\"nuevaClave123\"}";
        mockMvc.perform(post("/api/auth/cambiar-password")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestJson))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("El código de recuperación es inválido o ya fue usado."));
    }

    @Test
    public void testCambiarPasswordMuyCorta() throws Exception {
        String requestJson = "{\"token\":\"cualquiera\",\"nuevaPassword\":\"abc\"}";
        mockMvc.perform(post("/api/auth/cambiar-password")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestJson))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("La nueva contraseña debe tener al menos 6 caracteres."));
    }

    @Test
    public void testLoginUsuarioInexistente() throws Exception {
        String loginJson = "{\"email\":\"noexiste@test.com\",\"password\":\"123456\"}";
        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(loginJson))
                .andExpect(status().isUnauthorized());
    }
}