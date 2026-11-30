package com.upn.mantenia.DTO;

import com.upn.mantenia.Entidad.Enums.EstadoEquipo;
import com.upn.mantenia.Entidad.Equipo;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;

public final class EquipoDto {

    private EquipoDto() {
    }

    public record Request(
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

    public record Response(Integer idEquipo, String codigo, String nombre, String marca, String modelo,
                           String serie, LocalDate fechaAdquisicion, LocalDate fechaUltimoMantenimiento,
                           String estado, Integer idTipoEquipo, String tipoEquipo,
                           Integer idUbicacion, String ubicacion) {

        public static Response desde(Equipo e) {
            return new Response(e.getIdEquipo(), e.getCodigo(), e.getNombre(), e.getMarca(), e.getModelo(),
                    e.getSerie(), e.getFechaAdquisicion(), e.getFechaUltimoMantenimiento(), e.getEstado().name(),
                    e.getTipoEquipo().getIdTipoEquipo(), e.getTipoEquipo().getNombre(),
                    e.getUbicacion().getIdUbicacion(), e.getUbicacion().getNombre());
        }
    }
}
