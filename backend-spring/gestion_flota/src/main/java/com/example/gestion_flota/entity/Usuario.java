package com.example.gestion_flota.entity;

import jakarta.persistence.*;
import lombok.Data; // Si usas Lombok, esto ahorra los getters/setters

@Entity
@Table(name = "usuarios")
@Data
public class Usuario {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true, nullable = false)
    private String email;

    @Column(nullable = false)
    private String password; // Se guardará encriptada con BCrypt
}