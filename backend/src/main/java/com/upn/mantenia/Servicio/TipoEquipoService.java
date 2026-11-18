package com.upn.mantenia.Servicio;

import com.upn.mantenia.DTO.TipoEquipoRequest;
import com.upn.mantenia.DTO.TipoEquipoResponse;
import com.upn.mantenia.Entidad.TipoEquipo;
import com.upn.mantenia.Excepcion.RecursoNoEncontradoException;
import com.upn.mantenia.Excepcion.ReglaNegocioException;
import com.upn.mantenia.Repositorio.EquipoRepository;
import com.upn.mantenia.Repositorio.TipoEquipoRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class TipoEquipoService {

    private final TipoEquipoRepository tipoEquipoRepository;
    private final EquipoRepository equipoRepository;

    public TipoEquipoService(TipoEquipoRepository tipoEquipoRepository, EquipoRepository equipoRepository) {
        this.tipoEquipoRepository = tipoEquipoRepository;
        this.equipoRepository = equipoRepository;
    }

    @Transactional(readOnly = true)
    public List<TipoEquipoResponse> listar() {
        return tipoEquipoRepository.findAllByOrderByNombreAsc().stream()
                .map(TipoEquipoResponse::desde)
                .toList();
    }

    @Transactional
    public TipoEquipoResponse crear(TipoEquipoRequest request) {
        if (tipoEquipoRepository.existsByNombreIgnoreCase(request.nombre())) {
            throw new ReglaNegocioException("Ya existe un tipo de equipo con ese nombre");
        }
        TipoEquipo tipo = new TipoEquipo();
        tipo.setNombre(request.nombre().trim());
        tipo.setDescripcion(request.descripcion());
        tipo.setActivo(true);
        return TipoEquipoResponse.desde(tipoEquipoRepository.save(tipo));
    }

    @Transactional
    public TipoEquipoResponse actualizar(Integer id, TipoEquipoRequest request) {
        TipoEquipo tipo = obtenerEntidad(id);
        if (!tipo.getNombre().equalsIgnoreCase(request.nombre())
                && tipoEquipoRepository.existsByNombreIgnoreCase(request.nombre())) {
            throw new ReglaNegocioException("Ya existe un tipo de equipo con ese nombre");
        }
        tipo.setNombre(request.nombre().trim());
        tipo.setDescripcion(request.descripcion());
        return TipoEquipoResponse.desde(tipoEquipoRepository.save(tipo));
    }

    @Transactional
    public TipoEquipoResponse cambiarActivo(Integer id, Boolean activo) {
        TipoEquipo tipo = obtenerEntidad(id);
        tipo.setActivo(activo);
        return TipoEquipoResponse.desde(tipoEquipoRepository.save(tipo));
    }

    @Transactional
    public void eliminar(Integer id) {
        TipoEquipo tipo = obtenerEntidad(id);
        if (equipoRepository.countByTipoEquipoIdTipoEquipo(id) > 0) {
            throw new ReglaNegocioException("No se puede eliminar: existen equipos con este tipo");
        }
        tipoEquipoRepository.delete(tipo);
    }

    private TipoEquipo obtenerEntidad(Integer id) {
        return tipoEquipoRepository.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("Tipo de equipo no encontrado"));
    }
}
