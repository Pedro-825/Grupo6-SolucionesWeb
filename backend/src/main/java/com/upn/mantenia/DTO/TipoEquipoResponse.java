package com.upn.mantenia.DTO;

import com.upn.mantenia.Entidad.TipoEquipo;

public record TipoEquipoResponse(
        Integer idTipoEquipo,
        String nombre,
        String descripcion,
        Boolean activo
) {
    public static TipoEquipoResponse desde(TipoEquipo t) {
        return new TipoEquipoResponse(t.getIdTipoEquipo(), t.getNombre(), t.getDescripcion(), t.getActivo());
    }
}
