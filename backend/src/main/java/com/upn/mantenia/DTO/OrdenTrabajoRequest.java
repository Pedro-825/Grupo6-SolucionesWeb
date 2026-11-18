package com.upn.mantenia.DTO;

import com.upn.mantenia.Entidad.Prioridad;
import com.upn.mantenia.Entidad.TipoOrden;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;

public record OrdenTrabajoRequest(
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
