package com.upn.mantenia.Servicio;

import com.upn.mantenia.DTO.AuthDto;
import com.upn.mantenia.DTO.UsuarioDto;
import com.upn.mantenia.Entidad.Enums.EstadoUsuario;
import com.upn.mantenia.Entidad.Usuario;
import com.upn.mantenia.Excepcion.ApiException;
import com.upn.mantenia.Repositorio.UsuarioRepository;
import com.upn.mantenia.Security.JwtService;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

/** Valida el correo y la contrasena contra la BD y entrega el token JWT. */
@Service
public class AuthService {

    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    public AuthService(UsuarioRepository usuarioRepository, PasswordEncoder passwordEncoder, JwtService jwtService) {
        this.usuarioRepository = usuarioRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
    }

    public AuthDto.LoginResponse login(AuthDto.LoginRequest request) {
        Usuario usuario = usuarioRepository.findByCorreo(request.correo())
                .filter(u -> u.getEstado() == EstadoUsuario.ACTIVO)
                .filter(u -> passwordEncoder.matches(request.password(), u.getPassword()))
                .orElseThrow(() -> ApiException.noAutorizado("Correo o contrasena incorrectos"));

        return new AuthDto.LoginResponse(jwtService.generarToken(usuario), UsuarioDto.Response.desde(usuario));
    }

    /** Datos actuales del usuario que hizo la peticion (leidos de la BD, no del token). */
    public UsuarioDto.Response actual(String correo) {
        return usuarioRepository.findByCorreo(correo)
                .map(UsuarioDto.Response::desde)
                .orElseThrow(() -> ApiException.noEncontrado("Usuario no encontrado"));
    }
}
