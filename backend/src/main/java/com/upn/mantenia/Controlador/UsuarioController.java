package com.upn.mantenia.Controlador;

import com.upn.mantenia.DTO.UsuarioDto;
import com.upn.mantenia.Servicio.UsuarioService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;
import java.util.List;

/** Gestion de usuarios: solo ADMIN (excepto la lista de tecnicos, que usa el formulario de ordenes). */
@RestController
@RequestMapping("/api/usuarios")
public class UsuarioController {

    private final UsuarioService usuarioService;

    public UsuarioController(UsuarioService usuarioService) {
        this.usuarioService = usuarioService;
    }

    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    public List<UsuarioDto.Response> listar() {
        return usuarioService.listar();
    }

    @GetMapping("/tecnicos")
    public List<UsuarioDto.Response> tecnicosActivos() {
        return usuarioService.tecnicosActivos();
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public UsuarioDto.Response obtener(@PathVariable Integer id) {
        return usuarioService.obtener(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasRole('ADMIN')")
    public UsuarioDto.Response crear(@Valid @RequestBody UsuarioDto.Request request) {
        return usuarioService.crear(request);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public UsuarioDto.Response actualizar(@PathVariable Integer id, @Valid @RequestBody UsuarioDto.Request request) {
        return usuarioService.actualizar(id, request);
    }

    @PatchMapping("/{id}/estado")
    @PreAuthorize("hasRole('ADMIN')")
    public UsuarioDto.Response cambiarEstado(@PathVariable Integer id, @Valid @RequestBody UsuarioDto.Estado request,
                                             Principal principal) {
        return usuarioService.cambiarEstado(id, request.estado(), principal.getName());
    }
}
