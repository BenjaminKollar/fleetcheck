package com.example.gestion_flota.repository;

import com.example.gestion_flota.entity.EstadoEnvio;
import com.example.gestion_flota.entity.RegistroAlerta;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.List;

public interface RegistroAlertaRepository extends JpaRepository<RegistroAlerta, Long> {

    // ¿Ya se envió CON ÉXITO este aviso? El nombre es largo, pero Spring arma la consulta
    // leyéndolo. Un intento con estado ERROR no cuenta: se reintenta en la siguiente revisión.
    boolean existsByVencimientoIdAndCorreoAndDiasAntesAndFechaVencimientoAlertadaAndEstado(
            Long vencimientoId, String correo, int diasAntes,
            LocalDate fechaVencimientoAlertada, EstadoEnvio estado);

    List<RegistroAlerta> findByVencimientoId(Long vencimientoId);
}