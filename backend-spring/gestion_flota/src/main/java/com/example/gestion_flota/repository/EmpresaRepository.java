package com.example.gestion_flota.repository;

import com.example.gestion_flota.entity.Empresa;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface EmpresaRepository
        extends JpaRepository<Empresa, Long> {
    boolean existsByNombreIgnoreCase(String nombre);
}