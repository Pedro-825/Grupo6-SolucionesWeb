package com.upn.mantenia.DTO;

import com.upn.mantenia.Entidad.EstadoEquipo;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;

public record EquipoRequest(
        @NotBlank(message = "El codigo es obligatorio")
        @Size(max = 20, message = "El codigo no puede superar 20 caracteres")
        String codigo,

        @NotBlank(message = "El nombre es obligatorio")
        @Size(max = 100, message = "El nombre no puede superar 100 caracteres")
        String nombre,

        @Size(max = 60, message = "La marca no puede superar 60 caracteres")
        String marca,

        @Size(max = 60, message = "El modelo no puede superar 60 caracteres")
        String modelo,

        @Size(max = 60, message = "La serie no puede superar 60 caracteres")
        String serie,

        LocalDate fechaAdquisicion,
        LocalDate fechaUltimoMantenimiento,
        EstadoEquipo estado,

        @NotNull(message = "El tipo de equipo es obligatorio")
        Integer idTipoEquipo,

        @NotNull(message = "La ubicacion es obligatoria")
        Integer idUbicacion
) {
}
