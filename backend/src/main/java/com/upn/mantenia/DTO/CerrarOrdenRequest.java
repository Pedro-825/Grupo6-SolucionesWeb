package com.upn.mantenia.DTO;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

/**
 * Datos para cerrar una orden: diagnostico, solucion y costo de mano de obra.
 */
public record CerrarOrdenRequest(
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
