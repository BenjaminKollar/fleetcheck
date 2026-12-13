package com.example.gestion_flota.repository;

import com.example.gestion_flota.entity.Vehiculo;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.time.LocalDate;
import java.util.Optional;
import com.example.gestion_flota.entity.Empresa;

@Repository
public interface VehiculoRepository extends JpaRepository<Vehiculo, Long> {

    // Método para validar unicidad de patente y evitar duplicados en la base de datos
    Optional<Vehiculo> findByPatente(String patente);

    boolean existsByPatente(String patente);

    List<Vehiculo> findByPatenteContainingIgnoreCase(String patente);

    @Query("""
    SELECT v FROM Vehiculo v
    LEFT JOIN v.empresa e
    WHERE (:patente = '' OR
        LOCATE(LOWER(:patente), LOWER(v.patente)) > 0)
    AND (:empresaId IS NULL OR e.id = :empresaId)
    AND (
        :estado = ''
        OR
        (:estado = 'VENCIDO' AND EXISTS (
            SELECT x.id FROM Vencimiento x
            WHERE x.vehiculo = v
            AND x.fechaVencimiento < :hoy
        ))
        OR
        (:estado = 'POR_VENCER' AND EXISTS (
            SELECT x.id FROM Vencimiento x
            WHERE x.vehiculo = v
            AND x.fechaVencimiento BETWEEN :hoy AND :limite
        ) AND NOT EXISTS (
            SELECT x.id FROM Vencimiento x
            WHERE x.vehiculo = v
            AND x.fechaVencimiento < :hoy
        ))
        OR
        (:estado = 'VIGENTE' AND EXISTS (
            SELECT x.id FROM Vencimiento x
            WHERE x.vehiculo = v
        ) AND NOT EXISTS (
            SELECT x.id FROM Vencimiento x
            WHERE x.vehiculo = v
            AND x.fechaVencimiento <= :limite
        ))
    )
    """)
    List<Vehiculo> buscarConFiltros(
            @Param("patente") String patente,
            @Param("empresaId") Long empresaId,
            @Param("estado") String estado,
            @Param("hoy") LocalDate hoy,
            @Param("limite") LocalDate limite);

    @Query("SELECT e FROM Empresa e WHERE e.id = :id")
    Optional<Empresa> buscarEmpresaPorId(@Param("id") Long id);


}
