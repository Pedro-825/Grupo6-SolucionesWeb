package com.upn.mantenia.DTO;

import com.upn.mantenia.Entidad.EstadoUsuario;
import com.upn.mantenia.Entidad.Rol;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record UsuarioRequest(
        @NotBlank(message = "El codigo UPN es obligatorio")
        @Size(max = 20, message = "El codigo no puede superar 20 caracteres")
        String codigoUpn,

        @NotBlank(message = "El nombre es obligatorio")
        @Size(max = 100, message = "El nombre no puede superar 100 caracteres")
        String nombre,

        @NotBlank(message = "El correo es obligatorio")
        @Email(message = "El correo no tiene un formato valido")
        @Size(max = 120, message = "El correo no puede superar 120 caracteres")
        String correo,

        @Size(max = 100, message = "La contrasena no puede superar 100 caracteres")
        String password,

        @NotNull(message = "El rol es obligatorio")
        Rol rol,

        EstadoUsuario estado
) {
}
