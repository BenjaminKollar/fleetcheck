package com.example.gestion_flota.repository;

import com.example.gestion_flota.entity.Usuario;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface UsuarioRepository extends JpaRepository<Usuario, Long> {
    // Spring genera la consulta automáticamente por el nombre del método
    Optional<Usuario> findByEmail(String email);
}