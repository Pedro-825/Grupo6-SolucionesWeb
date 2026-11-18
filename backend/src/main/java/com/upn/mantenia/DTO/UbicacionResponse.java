package com.upn.mantenia.DTO;

import com.upn.mantenia.Entidad.Ubicacion;

public record UbicacionResponse(
        Integer idUbicacion,
        String nombre,
        String sede,
        String piso,
        String referencia,
        Boolean activo
) {
    public static UbicacionResponse desde(Ubicacion u) {
        return new UbicacionResponse(u.getIdUbicacion(), u.getNombre(), u.getSede(), u.getPiso(), u.getReferencia(), u.getActivo());
    }
}
