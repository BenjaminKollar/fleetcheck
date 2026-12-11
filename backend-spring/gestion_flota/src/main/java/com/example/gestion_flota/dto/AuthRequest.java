package com.example.gestion_flota.dto;

import lombok.Data;

@Data
public class AuthRequest {
    private String email;
    private String password;
}
