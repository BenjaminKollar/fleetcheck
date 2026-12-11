package com.example.gestion_flota.repository;

import com.example.gestion_flota.entity.Vencimiento;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

// Hereda de JpaRepository: ya trae save, findAll, findById, deleteById, count...
public interface VencimientoRepository extends JpaRepository<Vencimiento, Long> {

    // Spring genera la consulta leyendo el nombre:
    // SELECT * FROM vencimientos WHERE vehiculo_id = ?
    List<Vencimiento> findByVehiculoId(Long vehiculoId);
}