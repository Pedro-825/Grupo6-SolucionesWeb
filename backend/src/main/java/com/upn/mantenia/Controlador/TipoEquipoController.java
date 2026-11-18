package com.upn.mantenia.Controlador;

import com.upn.mantenia.DTO.ActivoRequest;
import com.upn.mantenia.DTO.TipoEquipoRequest;
import com.upn.mantenia.DTO.TipoEquipoResponse;
import com.upn.mantenia.Servicio.TipoEquipoService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/tipos-equipo")
public class TipoEquipoController {

    private final TipoEquipoService tipoEquipoService;

    public TipoEquipoController(TipoEquipoService tipoEquipoService) {
        this.tipoEquipoService = tipoEquipoService;
    }

    @GetMapping
    public List<TipoEquipoResponse> listar() {
        return tipoEquipoService.listar();
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<TipoEquipoResponse> crear(@Valid @RequestBody TipoEquipoRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(tipoEquipoService.crear(request));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public TipoEquipoResponse actualizar(@PathVariable Integer id, @Valid @RequestBody TipoEquipoRequest request) {
        return tipoEquipoService.actualizar(id, request);
    }

    @PatchMapping("/{id}/activo")
    @PreAuthorize("hasRole('ADMIN')")
    public TipoEquipoResponse cambiarActivo(@PathVariable Integer id, @Valid @RequestBody ActivoRequest request) {
        return tipoEquipoService.cambiarActivo(id, request.activo());
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> eliminar(@PathVariable Integer id) {
        tipoEquipoService.eliminar(id);
        return ResponseEntity.noContent().build();
    }
}
