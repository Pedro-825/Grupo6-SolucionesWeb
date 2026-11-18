package com.upn.mantenia.DTO;

import java.math.BigDecimal;
import java.util.List;

/**
 * Resumen del dashboard: indicadores, ordenes por estado y ordenes recientes.
 */
public record DashboardResumenDTO(
        long totalEquipos,
        long equiposOperativos,
        long ordenesAbiertas,
        long mantenimientosVencidos,
        BigDecimal costoMes,
        List<EstadoConteoDTO> ordenesPorEstado,
        List<OrdenTrabajoResponse> ordenesRecientes
) {
}
