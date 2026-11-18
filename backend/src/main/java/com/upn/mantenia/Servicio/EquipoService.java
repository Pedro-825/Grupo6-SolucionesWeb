package com.upn.mantenia.Servicio;

import com.upn.mantenia.DTO.EquipoRequest;
import com.upn.mantenia.DTO.EquipoResponse;
import com.upn.mantenia.Entidad.Equipo;
import com.upn.mantenia.Entidad.EstadoEquipo;
import com.upn.mantenia.Entidad.TipoEquipo;
import com.upn.mantenia.Entidad.Ubicacion;
import com.upn.mantenia.Excepcion.RecursoNoEncontradoException;
import com.upn.mantenia.Excepcion.ReglaNegocioException;
import com.upn.mantenia.Repositorio.EquipoRepository;
import com.upn.mantenia.Repositorio.OrdenTrabajoRepository;
import com.upn.mantenia.Repositorio.TipoEquipoRepository;
import com.upn.mantenia.Repositorio.UbicacionRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class EquipoService {

    private final EquipoRepository equipoRepository;
    private final TipoEquipoRepository tipoEquipoRepository;
    private final UbicacionRepository ubicacionRepository;
    private final OrdenTrabajoRepository ordenTrabajoRepository;

    public EquipoService(EquipoRepository equipoRepository,
                         TipoEquipoRepository tipoEquipoRepository,
                         UbicacionRepository ubicacionRepository,
                         OrdenTrabajoRepository ordenTrabajoRepository) {
        this.equipoRepository = equipoRepository;
        this.tipoEquipoRepository = tipoEquipoRepository;
        this.ubicacionRepository = ubicacionRepository;
        this.ordenTrabajoRepository = ordenTrabajoRepository;
    }

    @Transactional(readOnly = true)
    public List<EquipoResponse> listar(String texto, EstadoEquipo estado, Integer idTipo, Integer idUbicacion) {
        return equipoRepository.buscar(texto, estado, idTipo, idUbicacion).stream()
                .map(EquipoResponse::desde)
                .toList();
    }

    @Transactional(readOnly = true)
    public EquipoResponse obtener(Integer id) {
        return EquipoResponse.desde(obtenerEntidad(id));
    }

    @Transactional
    public EquipoResponse crear(EquipoRequest request) {
        if (equipoRepository.existsByCodigo(request.codigo())) {
            throw new ReglaNegocioException("Ya existe un equipo con ese codigo");
        }
        Equipo equipo = new Equipo();
        aplicar(equipo, request);
        return EquipoResponse.desde(equipoRepository.save(equipo));
    }

    @Transactional
    public EquipoResponse actualizar(Integer id, EquipoRequest request) {
        Equipo equipo = obtenerEntidad(id);
        if (!equipo.getCodigo().equalsIgnoreCase(request.codigo())
                && equipoRepository.existsByCodigo(request.codigo())) {
            throw new ReglaNegocioException("Ya existe un equipo con ese codigo");
        }
        aplicar(equipo, request);
        return EquipoResponse.desde(equipoRepository.save(equipo));
    }

    @Transactional
    public void eliminar(Integer id) {
        Equipo equipo = obtenerEntidad(id);
        if (ordenTrabajoRepository.countByEquipoIdEquipo(id) > 0) {
            throw new ReglaNegocioException("No se puede eliminar: el equipo tiene ordenes de trabajo");
        }
        equipoRepository.delete(equipo);
    }

    private void aplicar(Equipo equipo, EquipoRequest request) {
        TipoEquipo tipo = tipoEquipoRepository.findById(request.idTipoEquipo())
                .orElseThrow(() -> new RecursoNoEncontradoException("Tipo de equipo no encontrado"));
        Ubicacion ubicacion = ubicacionRepository.findById(request.idUbicacion())
                .orElseThrow(() -> new RecursoNoEncontradoException("Ubicacion no encontrada"));

        equipo.setCodigo(request.codigo().trim());
        equipo.setNombre(request.nombre().trim());
        equipo.setMarca(request.marca());
        equipo.setModelo(request.modelo());
        equipo.setSerie(request.serie());
        equipo.setFechaAdquisicion(request.fechaAdquisicion());
        equipo.setFechaUltimoMantenimiento(request.fechaUltimoMantenimiento());
        equipo.setEstado(request.estado() == null ? EstadoEquipo.OPERATIVO : request.estado());
        equipo.setTipoEquipo(tipo);
        equipo.setUbicacion(ubicacion);
    }

    private Equipo obtenerEntidad(Integer id) {
        return equipoRepository.findConRelaciones(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("Equipo no encontrado"));
    }
}
