package com.upn.mantenia.Controlador;

import com.upn.mantenia.DTO.CerrarOrdenRequest;
import com.upn.mantenia.DTO.OrdenTrabajoRequest;
import com.upn.mantenia.DTO.OrdenTrabajoResponse;
import com.upn.mantenia.Entidad.EstadoOrden;
import com.upn.mantenia.Repositorio.UsuarioRepository;
import com.upn.mantenia.Servicio.OrdenTrabajoService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;
import java.util.List;

@RestController
@RequestMapping("/api/ordenes")
public class OrdenTrabajoController {

    private final OrdenTrabajoService ordenTrabajoService;
    private final UsuarioRepository usuarioRepository;

    public OrdenTrabajoController(OrdenTrabajoService ordenTrabajoService, UsuarioRepository usuarioRepository) {
        this.ordenTrabajoService = ordenTrabajoService;
        this.usuarioRepository = usuarioRepository;
    }

    @GetMapping
    public List<OrdenTrabajoResponse> listar(@RequestParam(required = false) EstadoOrden estado,
                                             @RequestParam(required = false) Integer idTecnico,
                                             @RequestParam(required = false) String texto) {
        return ordenTrabajoService.listar(estado, idTecnico, texto);
    }

    @GetMapping("/mias")
    public List<OrdenTrabajoResponse> misOrdenes(Principal principal) {
        Integer id = usuarioRepository.findByCorreo(principal.getName())
                .orElseThrow(() -> new com.upn.mantenia.Excepcion.RecursoNoEncontradoException("Usuario no encontrado"))
                .getIdUsuario();
        return ordenTrabajoService.porTecnico(id);
    }

    @GetMapping("/{id}")
    public OrdenTrabajoResponse obtener(@PathVariable Integer id) {
        return ordenTrabajoService.obtener(id);
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<OrdenTrabajoResponse> crear(@Valid @RequestBody OrdenTrabajoRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(ordenTrabajoService.crear(request));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public OrdenTrabajoResponse actualizar(@PathVariable Integer id, @Valid @RequestBody OrdenTrabajoRequest request) {
        return ordenTrabajoService.actualizar(id, request);
    }

    @PatchMapping("/{id}/iniciar")
    @PreAuthorize("hasAnyRole('ADMIN','TECNICO')")
    public OrdenTrabajoResponse iniciar(@PathVariable Integer id, Principal principal) {
        return ordenTrabajoService.iniciar(id, principal.getName());
    }

    @PatchMapping("/{id}/cerrar")
    @PreAuthorize("hasAnyRole('ADMIN','TECNICO')")
    public OrdenTrabajoResponse cerrar(@PathVariable Integer id,
                                       @Valid @RequestBody CerrarOrdenRequest request,
                                       Principal principal) {
        return ordenTrabajoService.cerrar(id, request, principal.getName());
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> eliminar(@PathVariable Integer id) {
        ordenTrabajoService.eliminar(id);
        return ResponseEntity.noContent().build();
    }
}
