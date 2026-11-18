package com.upn.mantenia.DTO;

import com.upn.mantenia.Entidad.EstadoUsuario;
import jakarta.validation.constraints.NotNull;

/**
 * Cuerpo para cambiar el estado de un usuario.
 */
public record EstadoRequest(
        @NotNull(message = "El estado es obligatorio")
        EstadoUsuario estado
) {
}
