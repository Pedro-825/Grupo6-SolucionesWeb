package com.upn.mantenia.DTO;

import com.upn.mantenia.Entidad.OrdenTrabajo;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

public record OrdenTrabajoResponse(
        Integer idOrdenTrabajo,
        String codigo,
        String descripcion,
        String tipo,
        String estado,
        String prioridad,
        LocalDateTime fechaCreacion,
        LocalDate fechaProgramada,
        LocalDateTime fechaCierre,
        String diagnostico,
        String solucion,
        BigDecimal costo,
        String observacion,
        Integer idEquipo,
        String equipoCodigo,
        String equipoNombre,
        Integer idTecnico,
        String tecnicoNombre
) {
    public static OrdenTrabajoResponse desde(OrdenTrabajo o) {
        return new OrdenTrabajoResponse(
                o.getIdOrdenTrabajo(),
                o.getCodigo(),
                o.getDescripcion(),
                o.getTipo() == null ? null : o.getTipo().name(),
                o.getEstado() == null ? null : o.getEstado().name(),
                o.getPrioridad() == null ? null : o.getPrioridad().name(),
                o.getFechaCreacion(),
                o.getFechaProgramada(),
                o.getFechaCierre(),
                o.getDiagnostico(),
                o.getSolucion(),
                o.getCosto(),
                o.getObservacion(),
                o.getEquipo() == null ? null : o.getEquipo().getIdEquipo(),
                o.getEquipo() == null ? null : o.getEquipo().getCodigo(),
                o.getEquipo() == null ? null : o.getEquipo().getNombre(),
                o.getTecnico() == null ? null : o.getTecnico().getIdUsuario(),
                o.getTecnico() == null ? null : o.getTecnico().getNombre()
        );
    }
}
