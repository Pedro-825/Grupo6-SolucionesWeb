package com.upn.mantenia.Servicio;

import com.upn.mantenia.DTO.LoginRequest;
import com.upn.mantenia.DTO.LoginResponse;
import com.upn.mantenia.DTO.UsuarioSesionDTO;
import com.upn.mantenia.Entidad.Usuario;
import com.upn.mantenia.Excepcion.CredencialesInvalidasException;
import com.upn.mantenia.Excepcion.RecursoNoEncontradoException;
import com.upn.mantenia.Repositorio.UsuarioRepository;
import com.upn.mantenia.Security.JwtService;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.AuthenticationException;
import org.springframework.stereotype.Service;

/**
 * Logica de autenticacion: valida credenciales y emite el token JWT.
 */
@Service
public class AuthService {

    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;
    private final UsuarioRepository usuarioRepository;

    public AuthService(AuthenticationManager authenticationManager,
                       JwtService jwtService,
                       UsuarioRepository usuarioRepository) {
        this.authenticationManager = authenticationManager;
        this.jwtService = jwtService;
        this.usuarioRepository = usuarioRepository;
    }

    public LoginResponse login(LoginRequest request) {
        try {
            authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(request.correo(), request.password()));
        } catch (AuthenticationException ex) {
            throw new CredencialesInvalidasException("Correo o contrasena incorrectos");
        }

        Usuario usuario = usuarioRepository.findByCorreo(request.correo())
                .orElseThrow(() -> new RecursoNoEncontradoException("Usuario no encontrado"));

        String token = jwtService.generateToken(usuario);
        long expiraEn = jwtService.expirationMinutes() * 60;

        return new LoginResponse(token, "Bearer", expiraEn, UsuarioSesionDTO.desde(usuario));
    }

    public UsuarioSesionDTO obtenerActual(String correo) {
        Usuario usuario = usuarioRepository.findByCorreo(correo)
                .orElseThrow(() -> new RecursoNoEncontradoException("Usuario no encontrado"));
        return UsuarioSesionDTO.desde(usuario);
    }
}
