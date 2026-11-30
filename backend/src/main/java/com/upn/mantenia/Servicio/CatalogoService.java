package com.upn.mantenia.Servicio;

import com.upn.mantenia.DTO.CatalogoDto.*;
import com.upn.mantenia.Entidad.TipoEquipo;
import com.upn.mantenia.Entidad.Ubicacion;
import com.upn.mantenia.Excepcion.ApiException;
import com.upn.mantenia.Repositorio.EquipoRepository;
import com.upn.mantenia.Repositorio.TipoEquipoRepository;
import com.upn.mantenia.Repositorio.UbicacionRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** CRUD de los dos catalogos: tipos de equipo y ubicaciones. */
@Service
public class CatalogoService {

    private final TipoEquipoRepository tipoRepository;
    private final UbicacionRepository ubicacionRepository;
    private final EquipoRepository equipoRepository;

    public CatalogoService(TipoEquipoRepository tipoRepository, UbicacionRepository ubicacionRepository,
                           EquipoRepository equipoRepository) {
        this.tipoRepository = tipoRepository;
        this.ubicacionRepository = ubicacionRepository;
        this.equipoRepository = equipoRepository;
    }

    // ------------------------------------------------------------------ Tipos de equipo

    @Transactional(readOnly = true)
    public List<TipoResponse> listarTipos() {
        Map<Integer, Long> equipos = aMapa(equipoRepository.contarPorTipo());
        return tipoRepository.findAllByOrderByNombreAsc().stream()
                .map(t -> TipoResponse.desde(t, equipos.getOrDefault(t.getIdTipoEquipo(), 0L))).toList();
    }

    @Transactional
    public TipoResponse crearTipo(TipoRequest r) {
        if (tipoRepository.existsByNombreIgnoreCase(r.nombre())) {
            throw ApiException.conflicto("Ya existe un tipo de equipo con ese nombre");
        }
        return guardar(new TipoEquipo(), r);
    }

    @Transactional
    public TipoResponse actualizarTipo(Integer id, TipoRequest r) {
        TipoEquipo tipo = buscarTipo(id);
        if (!tipo.getNombre().equalsIgnoreCase(r.nombre()) && tipoRepository.existsByNombreIgnoreCase(r.nombre())) {
            throw ApiException.conflicto("Ya existe un tipo de equipo con ese nombre");
        }
        return guardar(tipo, r);
    }

    @Transactional
    public TipoResponse activarTipo(Integer id, Boolean activo) {
        TipoEquipo tipo = buscarTipo(id);
        tipo.setActivo(activo);
        return respuesta(tipoRepository.save(tipo));
    }

    @Transactional
    public void eliminarTipo(Integer id) {
        TipoEquipo tipo = buscarTipo(id);
        if (equipoRepository.countByTipoEquipoIdTipoEquipo(id) > 0) {
            throw ApiException.conflicto("No se puede eliminar: existen equipos con este tipo");
        }
        tipoRepository.delete(tipo);
    }

    private TipoResponse guardar(TipoEquipo tipo, TipoRequest r) {
        tipo.setNombre(r.nombre().trim());
        tipo.setDescripcion(r.descripcion());
        return respuesta(tipoRepository.save(tipo));
    }

    private TipoResponse respuesta(TipoEquipo t) {
        return TipoResponse.desde(t, equipoRepository.countByTipoEquipoIdTipoEquipo(t.getIdTipoEquipo()));
    }

    private TipoEquipo buscarTipo(Integer id) {
        return tipoRepository.findById(id)
                .orElseThrow(() -> ApiException.noEncontrado("Tipo de equipo no encontrado"));
    }

    // ------------------------------------------------------------------ Ubicaciones

    @Transactional(readOnly = true)
    public List<UbicacionResponse> listarUbicaciones() {
        Map<Integer, Long> equipos = aMapa(equipoRepository.contarPorUbicacion());
        return ubicacionRepository.findAllByOrderByNombreAsc().stream()
                .map(u -> UbicacionResponse.desde(u, equipos.getOrDefault(u.getIdUbicacion(), 0L))).toList();
    }

    @Transactional
    public UbicacionResponse crearUbicacion(UbicacionRequest r) {
        return guardar(new Ubicacion(), r);
    }

    @Transactional
    public UbicacionResponse actualizarUbicacion(Integer id, UbicacionRequest r) {
        return guardar(buscarUbicacion(id), r);
    }

    @Transactional
    public UbicacionResponse activarUbicacion(Integer id, Boolean activo) {
        Ubicacion ubicacion = buscarUbicacion(id);
        ubicacion.setActivo(activo);
        return respuesta(ubicacionRepository.save(ubicacion));
    }

    @Transactional
    public void eliminarUbicacion(Integer id) {
        Ubicacion ubicacion = buscarUbicacion(id);
        if (equipoRepository.countByUbicacionIdUbicacion(id) > 0) {
            throw ApiException.conflicto("No se puede eliminar: existen equipos en esta ubicacion");
        }
        ubicacionRepository.delete(ubicacion);
    }

    private UbicacionResponse guardar(Ubicacion ubicacion, UbicacionRequest r) {
        ubicacion.setNombre(r.nombre().trim());
        ubicacion.setSede(r.sede().trim());
        ubicacion.setPiso(r.piso().trim());
        ubicacion.setReferencia(r.referencia());
        return respuesta(ubicacionRepository.save(ubicacion));
    }

    private UbicacionResponse respuesta(Ubicacion u) {
        return UbicacionResponse.desde(u, equipoRepository.countByUbicacionIdUbicacion(u.getIdUbicacion()));
    }

    private Ubicacion buscarUbicacion(Integer id) {
        return ubicacionRepository.findById(id)
                .orElseThrow(() -> ApiException.noEncontrado("Ubicacion no encontrada"));
    }

    /** Convierte filas [id, cantidad] de una consulta GROUP BY en un mapa id -> cantidad. */
    private Map<Integer, Long> aMapa(List<Object[]> filas) {
        Map<Integer, Long> mapa = new HashMap<>();
        for (Object[] fila : filas) {
            mapa.put((Integer) fila[0], (Long) fila[1]);
        }
        return mapa;
    }
}
