package com.upn.mantenia.DTO;

import com.upn.mantenia.Entidad.Equipo;

import java.time.LocalDate;

public record EquipoResponse(
        Integer idEquipo,
        String codigo,
        String nombre,
        String marca,
        String modelo,
        String serie,
        LocalDate fechaAdquisicion,
        LocalDate fechaUltimoMantenimiento,
        String estado,
        Integer idTipoEquipo,
        String tipoEquipo,
        Integer idUbicacion,
        String ubicacion
) {
    public static EquipoResponse desde(Equipo e) {
        return new EquipoResponse(
                e.getIdEquipo(),
                e.getCodigo(),
                e.getNombre(),
                e.getMarca(),
                e.getModelo(),
                e.getSerie(),
                e.getFechaAdquisicion(),
                e.getFechaUltimoMantenimiento(),
                e.getEstado() == null ? null : e.getEstado().name(),
                e.getTipoEquipo() == null ? null : e.getTipoEquipo().getIdTipoEquipo(),
                e.getTipoEquipo() == null ? null : e.getTipoEquipo().getNombre(),
                e.getUbicacion() == null ? null : e.getUbicacion().getIdUbicacion(),
                e.getUbicacion() == null ? null : e.getUbicacion().getNombre()
        );
    }
}
