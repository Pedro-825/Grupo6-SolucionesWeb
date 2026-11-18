package com.upn.mantenia.DTO;

/**
 * Respuesta del login: token JWT e informacion del usuario.
 */
public record LoginResponse(
        String token,
        String tipo,
        long expiraEn,
        UsuarioSesionDTO usuario
) {
}
