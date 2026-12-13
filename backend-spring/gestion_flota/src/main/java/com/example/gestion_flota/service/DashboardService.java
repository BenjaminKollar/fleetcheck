package com.example.gestion_flota.service;

import com.example.gestion_flota.dto.DashboardDTO;
import com.example.gestion_flota.entity.EstadoVencimiento;
import com.example.gestion_flota.entity.Vencimiento;
import com.example.gestion_flota.repository.VehiculoRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.ZoneId;

@Service
public class DashboardService {

    private final VehiculoRepository vehiculoRepository;

    public DashboardService(VehiculoRepository vehiculoRepository) {
        this.vehiculoRepository = vehiculoRepository;
    }

    @Transactional(readOnly = true, isolation = Isolation.REPEATABLE_READ)
    public DashboardDTO obtenerResumen() {

        LocalDate hoy = LocalDate.now(
                ZoneId.of("America/Santiago"));

        LocalDate limite = hoy.plusDays(
                Vencimiento.DIAS_POR_VENCER);

        long total = vehiculoRepository.count();

        long vigentes = vehiculoRepository.buscarConFiltros(
                "", null, EstadoVencimiento.VIGENTE.name(),
                hoy, limite).size();

        long porVencer = vehiculoRepository.buscarConFiltros(
                "", null, EstadoVencimiento.POR_VENCER.name(),
                hoy, limite).size();

        long vencidos = vehiculoRepository.buscarConFiltros(
                "", null, EstadoVencimiento.VENCIDO.name(),
                hoy, limite).size();

        long sinVencimientos =
                total - vigentes - porVencer - vencidos;

        return new DashboardDTO(
                total,
                vigentes,
                porVencer,
                vencidos,
                sinVencimientos);
    }
}