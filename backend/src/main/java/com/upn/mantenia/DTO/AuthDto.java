package com.upn.mantenia.DTO;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

/** Datos de entrada y salida del inicio de sesion. */
public final class AuthDto {

    private AuthDto() {
    }

    public record LoginRequest(
            @NotBlank(message = "El correo es obligatorio")
            @Email(message = "El correo no tiene un formato valido")
            String correo,

            @NotBlank(message = "La contrasena es obligatoria")
            String password
    ) {
    }

    public record LoginResponse(String token, UsuarioDto.Response usuario) {
    }
}
