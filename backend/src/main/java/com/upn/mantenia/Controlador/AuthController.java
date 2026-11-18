package com.upn.mantenia.Controlador;

import com.upn.mantenia.DTO.LoginRequest;
import com.upn.mantenia.DTO.LoginResponse;
import com.upn.mantenia.DTO.UsuarioSesionDTO;
import com.upn.mantenia.Servicio.AuthService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/login")
    public ResponseEntity<LoginResponse> login(@Valid @RequestBody LoginRequest request) {
        return ResponseEntity.ok(authService.login(request));
    }

    @GetMapping("/me")
    public ResponseEntity<UsuarioSesionDTO> me(Principal principal) {
        return ResponseEntity.ok(authService.obtenerActual(principal.getName()));
    }
}
