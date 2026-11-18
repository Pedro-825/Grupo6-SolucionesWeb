package com.upn.mantenia.Controlador;

import com.upn.mantenia.DTO.EquipoRequest;
import com.upn.mantenia.DTO.EquipoResponse;
import com.upn.mantenia.DTO.OrdenTrabajoResponse;
import com.upn.mantenia.Entidad.EstadoEquipo;
import com.upn.mantenia.Servicio.EquipoService;
import com.upn.mantenia.Servicio.OrdenTrabajoService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/equipos")
public class EquipoController {

    private final EquipoService equipoService;
    private final OrdenTrabajoService ordenTrabajoService;

    public EquipoController(EquipoService equipoService, OrdenTrabajoService ordenTrabajoService) {
        this.equipoService = equipoService;
        this.ordenTrabajoService = ordenTrabajoService;
    }

    @GetMapping
    public List<EquipoResponse> listar(@RequestParam(required = false) String texto,
                                       @RequestParam(required = false) EstadoEquipo estado,
                                       @RequestParam(required = false) Integer idTipo,
                                       @RequestParam(required = false) Integer idUbicacion) {
        return equipoService.listar(texto, estado, idTipo, idUbicacion);
    }

    @GetMapping("/{id}")
    public EquipoResponse obtener(@PathVariable Integer id) {
        return equipoService.obtener(id);
    }

    @GetMapping("/{id}/ordenes")
    public List<OrdenTrabajoResponse> ordenes(@PathVariable Integer id) {
        return ordenTrabajoService.porEquipo(id);
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<EquipoResponse> crear(@Valid @RequestBody EquipoRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(equipoService.crear(request));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public EquipoResponse actualizar(@PathVariable Integer id, @Valid @RequestBody EquipoRequest request) {
        return equipoService.actualizar(id, request);
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> eliminar(@PathVariable Integer id) {
        equipoService.eliminar(id);
        return ResponseEntity.noContent().build();
    }
}
