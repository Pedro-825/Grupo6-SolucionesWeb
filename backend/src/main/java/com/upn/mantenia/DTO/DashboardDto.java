package com.upn.mantenia.DTO;

import java.math.BigDecimal;
import java.util.List;

/** Resumen que muestra el dashboard. Todo se calcula con consultas a la BD. */
public final class DashboardDto {

    private DashboardDto() {
    }

    /** Cantidad de registros por estado (por ejemplo: PENDIENTE = 4). */
    public record Conteo(String estado, long total) {
    }

    public record Resumen(
            long totalEquipos,
            long equiposOperativos,
            long ordenesAbiertas,
            long mantenimientosVencidos,
            BigDecimal costoMes,
            BigDecimal costoTotal,
            List<Conteo> equiposPorEstado,
            List<Conteo> ordenesPorEstado,
            List<OrdenDto.Response> ordenesVencidas,
            List<OrdenDto.Response> ordenesRecientes
    ) {
    }
}
