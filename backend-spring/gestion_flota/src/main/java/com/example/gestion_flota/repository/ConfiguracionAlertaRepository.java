package com.example.gestion_flota.repository;

import com.example.gestion_flota.entity.ConfiguracionAlerta;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ConfiguracionAlertaRepository extends JpaRepository<ConfiguracionAlerta, Long> {

    // Spring lee el nombre del método y arma la consulta solo:
    // "buscar por vehiculo.id". No hay que escribir SQL.
    List<ConfiguracionAlerta> findByVehiculoId(Long vehiculoId);
    
    // Pregunta "¿ya existe esta combinación?". Spring arma la consulta leyendo el nombre.
    boolean existsByVehiculoIdAndCorreoAndDiasAntes(Long vehiculoId, String correo, int diasAntes);
}