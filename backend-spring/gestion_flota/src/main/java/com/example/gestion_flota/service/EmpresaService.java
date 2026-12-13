package com.example.gestion_flota.service;

import com.example.gestion_flota.entity.Empresa;
import com.example.gestion_flota.repository.EmpresaRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class EmpresaService {

    private final EmpresaRepository empresaRepository;

    public EmpresaService(EmpresaRepository empresaRepository) {
        this.empresaRepository = empresaRepository;
    }

    public List<Empresa> obtenerTodas() {
        return empresaRepository.findAll();
    }

    public Empresa registrarEmpresa(Empresa empresa) {

        String nombre = empresa.getNombre().trim();

        if (empresaRepository.existsByNombreIgnoreCase(nombre)) {
            throw new IllegalArgumentException(
                    "La empresa ya está registrada.");
        }

        empresa.setId(null);
        empresa.setNombre(nombre);

        return empresaRepository.save(empresa);
    }
}