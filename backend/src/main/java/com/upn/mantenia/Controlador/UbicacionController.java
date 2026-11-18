package com.upn.mantenia.Controlador;

import com.upn.mantenia.DTO.ActivoRequest;
import com.upn.mantenia.DTO.UbicacionRequest;
import com.upn.mantenia.DTO.UbicacionResponse;
import com.upn.mantenia.Servicio.UbicacionService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/ubicaciones")
public class UbicacionController {

    private final UbicacionService ubicacionService;

    public UbicacionController(UbicacionService ubicacionService) {
        this.ubicacionService = ubicacionService;
    }

    @GetMapping
    public List<UbicacionResponse> listar() {
        return ubicacionService.listar();
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<UbicacionResponse> crear(@Valid @RequestBody UbicacionRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(ubicacionService.crear(request));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public UbicacionResponse actualizar(@PathVariable Integer id, @Valid @RequestBody UbicacionRequest request) {
        return ubicacionService.actualizar(id, request);
    }

    @PatchMapping("/{id}/activo")
    @PreAuthorize("hasRole('ADMIN')")
    public UbicacionResponse cambiarActivo(@PathVariable Integer id, @Valid @RequestBody ActivoRequest request) {
        return ubicacionService.cambiarActivo(id, request.activo());
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> eliminar(@PathVariable Integer id) {
        ubicacionService.eliminar(id);
        return ResponseEntity.noContent().build();
    }
}
