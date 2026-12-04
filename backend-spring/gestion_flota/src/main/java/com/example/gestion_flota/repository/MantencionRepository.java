package com.example.gestion_flota.repository;

import com.example.gestion_flota.entity.Mantencion;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface MantencionRepository extends JpaRepository<Mantencion, Long> {

    // Spring genera la consulta solo a partir del nombre del método:
    // "buscar por vehiculo.id" -> SELECT * FROM mantenciones WHERE vehiculo_id = ?
    List<Mantencion> findByVehiculoId(Long vehiculoId);
}