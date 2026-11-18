package com.upn.mantenia.DTO;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record UbicacionRequest(
        @NotBlank(message = "El nombre es obligatorio")
        @Size(max = 100, message = "El nombre no puede superar 100 caracteres")
        String nombre,

        @NotBlank(message = "La sede es obligatoria")
        @Size(max = 80, message = "La sede no puede superar 80 caracteres")
        String sede,

        @NotBlank(message = "El piso es obligatorio")
        @Size(max = 20, message = "El piso no puede superar 20 caracteres")
        String piso,

        @Size(max = 150, message = "La referencia no puede superar 150 caracteres")
        String referencia
) {
}
