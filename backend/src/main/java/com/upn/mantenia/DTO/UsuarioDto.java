package com.upn.mantenia.DTO;

import com.upn.mantenia.Entidad.Enums.EstadoUsuario;
import com.upn.mantenia.Entidad.Enums.Rol;
import com.upn.mantenia.Entidad.Usuario;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public final class UsuarioDto {

    private UsuarioDto() {
    }

    public record Request(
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

    /** Nunca incluye la contrasena. ordenesAbiertas = pendientes + en proceso asignadas al usuario. */
    public record Response(Integer idUsuario, String codigoUpn, String nombre, String correo,
                           String rol, String estado, long ordenesAbiertas) {

        public static Response desde(Usuario u, long ordenesAbiertas) {
            return new Response(u.getIdUsuario(), u.getCodigoUpn(), u.getNombre(), u.getCorreo(),
                    u.getRol().name(), u.getEstado().name(), ordenesAbiertas);
        }

        public static Response desde(Usuario u) {
            return desde(u, 0);
        }
    }

    /** Cuerpo para activar o desactivar un usuario. */
    public record Estado(@NotNull(message = "El estado es obligatorio") EstadoUsuario estado) {
    }
}
