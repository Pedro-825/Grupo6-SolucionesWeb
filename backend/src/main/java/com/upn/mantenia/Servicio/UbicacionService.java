package com.upn.mantenia.Servicio;

import com.upn.mantenia.DTO.UbicacionRequest;
import com.upn.mantenia.DTO.UbicacionResponse;
import com.upn.mantenia.Entidad.Ubicacion;
import com.upn.mantenia.Excepcion.RecursoNoEncontradoException;
import com.upn.mantenia.Excepcion.ReglaNegocioException;
import com.upn.mantenia.Repositorio.EquipoRepository;
import com.upn.mantenia.Repositorio.UbicacionRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class UbicacionService {

    private final UbicacionRepository ubicacionRepository;
    private final EquipoRepository equipoRepository;

    public UbicacionService(UbicacionRepository ubicacionRepository, EquipoRepository equipoRepository) {
        this.ubicacionRepository = ubicacionRepository;
        this.equipoRepository = equipoRepository;
    }

    @Transactional(readOnly = true)
    public List<UbicacionResponse> listar() {
        return ubicacionRepository.findAllByOrderByNombreAsc().stream()
                .map(UbicacionResponse::desde)
                .toList();
    }

    @Transactional
    public UbicacionResponse crear(UbicacionRequest request) {
        Ubicacion ubicacion = new Ubicacion();
        ubicacion.setNombre(request.nombre().trim());
        ubicacion.setSede(request.sede().trim());
        ubicacion.setPiso(request.piso().trim());
        ubicacion.setReferencia(request.referencia());
        ubicacion.setActivo(true);
        return UbicacionResponse.desde(ubicacionRepository.save(ubicacion));
    }

    @Transactional
    public UbicacionResponse actualizar(Integer id, UbicacionRequest request) {
        Ubicacion ubicacion = obtenerEntidad(id);
        ubicacion.setNombre(request.nombre().trim());
        ubicacion.setSede(request.sede().trim());
        ubicacion.setPiso(request.piso().trim());
        ubicacion.setReferencia(request.referencia());
        return UbicacionResponse.desde(ubicacionRepository.save(ubicacion));
    }

    @Transactional
    public UbicacionResponse cambiarActivo(Integer id, Boolean activo) {
        Ubicacion ubicacion = obtenerEntidad(id);
        ubicacion.setActivo(activo);
        return UbicacionResponse.desde(ubicacionRepository.save(ubicacion));
    }

    @Transactional
    public void eliminar(Integer id) {
        Ubicacion ubicacion = obtenerEntidad(id);
        if (equipoRepository.countByUbicacionIdUbicacion(id) > 0) {
            throw new ReglaNegocioException("No se puede eliminar: existen equipos en esta ubicacion");
        }
        ubicacionRepository.delete(ubicacion);
    }

    private Ubicacion obtenerEntidad(Integer id) {
        return ubicacionRepository.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("Ubicacion no encontrada"));
    }
}
