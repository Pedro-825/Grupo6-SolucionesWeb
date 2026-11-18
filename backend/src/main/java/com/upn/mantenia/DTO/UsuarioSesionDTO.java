package com.upn.mantenia.DTO;

import com.upn.mantenia.Entidad.Usuario;

/**
 * Datos publicos del usuario autenticado (sin contrasena).
 */
public record UsuarioSesionDTO(
        Integer idUsuario,
        String nombre,
        String correo,
        String rol
) {
    public static UsuarioSesionDTO desde(Usuario u) {
        return new UsuarioSesionDTO(
                u.getIdUsuario(),
                u.getNombre(),
                u.getCorreo(),
                u.getRol().name()
        );
    }
}
