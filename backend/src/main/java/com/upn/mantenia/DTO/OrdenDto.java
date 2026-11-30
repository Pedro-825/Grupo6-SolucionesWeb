package com.upn.mantenia.DTO;

import com.upn.mantenia.Entidad.Enums.Prioridad;
import com.upn.mantenia.Entidad.Enums.TipoOrden;
import com.upn.mantenia.Entidad.OrdenTrabajo;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

public final class OrdenDto {

    private OrdenDto() {
    }

    /** Datos para crear o editar una orden. */
    public record Request(
            @NotNull(message = "El equipo es obligatorio")
            Integer idEquipo,

            Integer idTecnico,

            @NotNull(message = "El tipo es obligatorio")
            TipoOrden tipo,

            Prioridad prioridad,

            @NotBlank(message = "La descripcion es obligatoria")
            @Size(max = 250, message = "La descripcion no puede superar 250 caracteres")
            String descripcion,

            LocalDate fechaProgramada,

            @Size(max = 300, message = "La observacion no puede superar 300 caracteres")
            String observacion
    ) {
    }

    /** Datos para cerrar una orden: diagnostico, solucion y costo de mano de obra. */
    public record Cerrar(
            @NotBlank(message = "El diagnostico es obligatorio")
            @Size(max = 300, message = "El diagnostico no puede superar 300 caracteres")
            String diagnostico,

            @NotBlank(message = "La solucion es obligatoria")
            @Size(max = 300, message = "La solucion no puede superar 300 caracteres")
            String solucion,

            @NotNull(message = "El costo de mano de obra es obligatorio")
            @DecimalMin(value = "0.0", message = "El costo no puede ser negativo")
            BigDecimal costoManoObra
    ) {
    }

    public record Response(Integer idOrdenTrabajo, String codigo, String descripcion, String tipo,
                           String estado, String prioridad, LocalDateTime fechaCreacion,
                           LocalDate fechaProgramada, LocalDateTime fechaCierre, String diagnostico,
                           String solucion, BigDecimal costo, String observacion, Integer idEquipo,
                           String equipoCodigo, String equipoNombre, Integer idTecnico, String tecnicoNombre) {

        public static Response desde(OrdenTrabajo o) {
            boolean conTecnico = o.getTecnico() != null;
            return new Response(o.getIdOrdenTrabajo(), o.getCodigo(), o.getDescripcion(), o.getTipo().name(),
                    o.getEstado().name(), o.getPrioridad().name(), o.getFechaCreacion(), o.getFechaProgramada(),
                    o.getFechaCierre(), o.getDiagnostico(), o.getSolucion(), o.getCosto(), o.getObservacion(),
                    o.getEquipo().getIdEquipo(), o.getEquipo().getCodigo(), o.getEquipo().getNombre(),
                    conTecnico ? o.getTecnico().getIdUsuario() : null,
                    conTecnico ? o.getTecnico().getNombre() : null);
        }
    }
}
