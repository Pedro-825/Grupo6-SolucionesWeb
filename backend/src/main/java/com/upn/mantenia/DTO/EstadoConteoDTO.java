package com.upn.mantenia.DTO;

/**
 * Cantidad de elementos agrupados por un valor (por ejemplo, ordenes por estado).
 */
public record EstadoConteoDTO(
        String estado,
        long total
) {
}
