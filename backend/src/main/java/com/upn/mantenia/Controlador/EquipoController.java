package com.upn.mantenia.Controlador;

import com.upn.mantenia.DTO.EquipoDto;
import com.upn.mantenia.DTO.OrdenDto;
import com.upn.mantenia.Entidad.Enums.EstadoEquipo;
import com.upn.mantenia.Servicio.EquipoService;
import com.upn.mantenia.Servicio.OrdenTrabajoService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/** Consultar: cualquier usuario. Crear, editar y eliminar: solo ADMIN. */
@RestController
@RequestMapping("/api/equipos")
public class EquipoController {

    private final EquipoService equipoService;
    private final OrdenTrabajoService ordenService;

    public EquipoController(EquipoService equipoService, OrdenTrabajoService ordenService) {
        this.equipoService = equipoService;
        this.ordenService = ordenService;
    }

    @GetMapping
    public List<EquipoDto.Response> listar(@RequestParam(required = false) String texto,
                                           @RequestParam(required = false) EstadoEquipo estado,
                                           @RequestParam(required = false) Integer idTipo,
                                           @RequestParam(required = false) Integer idUbicacion) {
        return equipoService.listar(texto, estado, idTipo, idUbicacion);
    }

    @GetMapping("/{id}")
    public EquipoDto.Response obtener(@PathVariable Integer id) {
        return equipoService.obtener(id);
    }

    /** Historial de ordenes del equipo. */
    @GetMapping("/{id}/ordenes")
    public List<OrdenDto.Response> ordenes(@PathVariable Integer id) {
        return ordenService.porEquipo(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasRole('ADMIN')")
    public EquipoDto.Response crear(@Valid @RequestBody EquipoDto.Request request) {
        return equipoService.crear(request);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public EquipoDto.Response actualizar(@PathVariable Integer id, @Valid @RequestBody EquipoDto.Request request) {
        return equipoService.actualizar(id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @PreAuthorize("hasRole('ADMIN')")
    public void eliminar(@PathVariable Integer id) {
        equipoService.eliminar(id);
    }
}
