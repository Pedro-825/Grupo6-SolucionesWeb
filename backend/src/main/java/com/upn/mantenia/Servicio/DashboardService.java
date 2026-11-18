package com.upn.mantenia.Servicio;

import com.upn.mantenia.DTO.DashboardResumenDTO;
import com.upn.mantenia.DTO.EstadoConteoDTO;
import com.upn.mantenia.DTO.OrdenTrabajoResponse;
import com.upn.mantenia.Entidad.EstadoEquipo;
import com.upn.mantenia.Entidad.EstadoOrden;
import com.upn.mantenia.Repositorio.EquipoRepository;
import com.upn.mantenia.Repositorio.OrdenTrabajoRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Service
public class DashboardService {

    private final EquipoRepository equipoRepository;
    private final OrdenTrabajoRepository ordenTrabajoRepository;

    public DashboardService(EquipoRepository equipoRepository, OrdenTrabajoRepository ordenTrabajoRepository) {
        this.equipoRepository = equipoRepository;
        this.ordenTrabajoRepository = ordenTrabajoRepository;
    }

    @Transactional(readOnly = true)
    public DashboardResumenDTO resumen() {
        long totalEquipos = equipoRepository.count();
        long equiposOperativos = equipoRepository.countByEstado(EstadoEquipo.OPERATIVO);

        List<EstadoOrden> abiertos = List.of(EstadoOrden.PENDIENTE, EstadoOrden.EN_PROCESO);
        long ordenesAbiertas = ordenTrabajoRepository.countByEstadoIn(abiertos);
        long mantenimientosVencidos = ordenTrabajoRepository.contarVencidas(abiertos, LocalDate.now());

        LocalDateTime inicioMes = LocalDate.now().withDayOfMonth(1).atStartOfDay();
        BigDecimal costoMes = ordenTrabajoRepository.sumarCostoEntre(EstadoOrden.CERRADA, inicioMes, LocalDateTime.now());

        List<EstadoConteoDTO> ordenesPorEstado = new ArrayList<>();
        for (Object[] fila : ordenTrabajoRepository.contarPorEstado()) {
            EstadoOrden estado = (EstadoOrden) fila[0];
            long total = (Long) fila[1];
            ordenesPorEstado.add(new EstadoConteoDTO(estado.name(), total));
        }

        List<OrdenTrabajoResponse> recientes = ordenTrabajoRepository.findTop5ByOrderByFechaCreacionDesc().stream()
                .map(OrdenTrabajoResponse::desde)
                .toList();

        return new DashboardResumenDTO(
                totalEquipos, equiposOperativos, ordenesAbiertas, mantenimientosVencidos,
                costoMes, ordenesPorEstado, recientes);
    }
}
