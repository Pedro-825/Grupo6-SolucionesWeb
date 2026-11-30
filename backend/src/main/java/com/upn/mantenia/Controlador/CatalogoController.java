package com.upn.mantenia.Controlador;

import com.upn.mantenia.DTO.CatalogoDto.*;
import com.upn.mantenia.Servicio.CatalogoService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/** Tipos de equipo y ubicaciones. Consultar: cualquier usuario. Modificar: solo ADMIN. */
@RestController
@RequestMapping("/api")
public class CatalogoController {

    private final CatalogoService catalogoService;

    public CatalogoController(CatalogoService catalogoService) {
        this.catalogoService = catalogoService;
    }

    // ------------------------------------------------------------------ /api/tipos-equipo

    @GetMapping("/tipos-equipo")
    public List<TipoResponse> listarTipos() {
        return catalogoService.listarTipos();
    }

    @PostMapping("/tipos-equipo")
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasRole('ADMIN')")
    public TipoResponse crearTipo(@Valid @RequestBody TipoRequest request) {
        return catalogoService.crearTipo(request);
    }

    @PutMapping("/tipos-equipo/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public TipoResponse actualizarTipo(@PathVariable Integer id, @Valid @RequestBody TipoRequest request) {
        return catalogoService.actualizarTipo(id, request);
    }

    @PatchMapping("/tipos-equipo/{id}/activo")
    @PreAuthorize("hasRole('ADMIN')")
    public TipoResponse activarTipo(@PathVariable Integer id, @Valid @RequestBody Activo request) {
        return catalogoService.activarTipo(id, request.activo());
    }

    @DeleteMapping("/tipos-equipo/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @PreAuthorize("hasRole('ADMIN')")
    public void eliminarTipo(@PathVariable Integer id) {
        catalogoService.eliminarTipo(id);
    }

    // ------------------------------------------------------------------ /api/ubicaciones

    @GetMapping("/ubicaciones")
    public List<UbicacionResponse> listarUbicaciones() {
        return catalogoService.listarUbicaciones();
    }

    @PostMapping("/ubicaciones")
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasRole('ADMIN')")
    public UbicacionResponse crearUbicacion(@Valid @RequestBody UbicacionRequest request) {
        return catalogoService.crearUbicacion(request);
    }

    @PutMapping("/ubicaciones/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public UbicacionResponse actualizarUbicacion(@PathVariable Integer id, @Valid @RequestBody UbicacionRequest request) {
        return catalogoService.actualizarUbicacion(id, request);
    }

    @PatchMapping("/ubicaciones/{id}/activo")
    @PreAuthorize("hasRole('ADMIN')")
    public UbicacionResponse activarUbicacion(@PathVariable Integer id, @Valid @RequestBody Activo request) {
        return catalogoService.activarUbicacion(id, request.activo());
    }

    @DeleteMapping("/ubicaciones/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @PreAuthorize("hasRole('ADMIN')")
    public void eliminarUbicacion(@PathVariable Integer id) {
        catalogoService.eliminarUbicacion(id);
    }
}
