package com.upn.mantenia.DTO;

import com.upn.mantenia.Entidad.Usuario;

public record UsuarioResponse(
        Integer idUsuario,
        String codigoUpn,
        String nombre,
        String correo,
        String rol,
        String estado
) {
    public static UsuarioResponse desde(Usuario u) {
        return new UsuarioResponse(
                u.getIdUsuario(),
                u.getCodigoUpn(),
                u.getNombre(),
                u.getCorreo(),
                u.getRol() == null ? null : u.getRol().name(),
                u.getEstado() == null ? null : u.getEstado().name()
        );
    }
}
