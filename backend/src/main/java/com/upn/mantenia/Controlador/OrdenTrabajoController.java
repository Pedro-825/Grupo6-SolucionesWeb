package com.upn.mantenia.Controlador;

import com.upn.mantenia.DTO.OrdenDto;
import com.upn.mantenia.Entidad.Enums.EstadoOrden;
import com.upn.mantenia.Servicio.OrdenTrabajoService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;
import java.util.List;

/**
 * Consultar: cualquier usuario. Crear, editar y eliminar: solo ADMIN.
 * Iniciar y cerrar: ADMIN o el tecnico asignado (se valida en el servicio).
 */
@RestController
@RequestMapping("/api/ordenes")
public class OrdenTrabajoController {

    private final OrdenTrabajoService ordenService;

    public OrdenTrabajoController(OrdenTrabajoService ordenService) {
        this.ordenService = ordenService;
    }

    @GetMapping
    public List<OrdenDto.Response> listar(@RequestParam(required = false) EstadoOrden estado,
                                          @RequestParam(required = false) Integer idTecnico,
                                          @RequestParam(required = false) String texto) {
        return ordenService.listar(estado, idTecnico, texto);
    }

    /** Ordenes asignadas al usuario logueado (vista del tecnico). */
    @GetMapping("/mias")
    public List<OrdenDto.Response> misOrdenes(Principal principal) {
        return ordenService.misOrdenes(principal.getName());
    }

    @GetMapping("/{id}")
    public OrdenDto.Response obtener(@PathVariable Integer id) {
        return ordenService.obtener(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasRole('ADMIN')")
    public OrdenDto.Response crear(@Valid @RequestBody OrdenDto.Request request) {
        return ordenService.crear(request);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public OrdenDto.Response actualizar(@PathVariable Integer id, @Valid @RequestBody OrdenDto.Request request) {
        return ordenService.actualizar(id, request);
    }

    @PatchMapping("/{id}/iniciar")
    public OrdenDto.Response iniciar(@PathVariable Integer id, Principal principal) {
        return ordenService.iniciar(id, principal.getName());
    }

    @PatchMapping("/{id}/cerrar")
    public OrdenDto.Response cerrar(@PathVariable Integer id, @Valid @RequestBody OrdenDto.Cerrar request,
                                    Principal principal) {
        return ordenService.cerrar(id, request, principal.getName());
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @PreAuthorize("hasRole('ADMIN')")
    public void eliminar(@PathVariable Integer id) {
        ordenService.eliminar(id);
    }
}
