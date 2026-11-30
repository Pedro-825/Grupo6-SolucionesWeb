package com.upn.mantenia.Controlador;

import com.upn.mantenia.DTO.AuthDto;
import com.upn.mantenia.DTO.UsuarioDto;
import com.upn.mantenia.Servicio.AuthService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    /** Publico. Devuelve el token JWT y los datos del usuario. */
    @PostMapping("/login")
    public AuthDto.LoginResponse login(@Valid @RequestBody AuthDto.LoginRequest request) {
        return authService.login(request);
    }

    /** Datos del usuario logueado, leidos de la BD. */
    @GetMapping("/me")
    public UsuarioDto.Response me(Principal principal) {
        return authService.actual(principal.getName());
    }
}
