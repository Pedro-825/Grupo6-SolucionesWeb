package com.upn.mantenia.DTO;

import jakarta.validation.constraints.NotNull;

/**
 * Cuerpo para activar o desactivar un catalogo.
 */
public record ActivoRequest(
        @NotNull(message = "El campo activo es obligatorio")
        Boolean activo
) {
}
