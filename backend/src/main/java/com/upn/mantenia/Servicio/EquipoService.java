package com.upn.mantenia.Servicio;

import com.upn.mantenia.DTO.EquipoDto;
import com.upn.mantenia.Entidad.Enums.EstadoEquipo;
import com.upn.mantenia.Entidad.Equipo;
import com.upn.mantenia.Excepcion.ApiException;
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
    private final TipoEquipoRepository tipoRepository;
    private final UbicacionRepository ubicacionRepository;
    private final OrdenTrabajoRepository ordenRepository;

    public EquipoService(EquipoRepository equipoRepository, TipoEquipoRepository tipoRepository,
                         UbicacionRepository ubicacionRepository, OrdenTrabajoRepository ordenRepository) {
        this.equipoRepository = equipoRepository;
        this.tipoRepository = tipoRepository;
        this.ubicacionRepository = ubicacionRepository;
        this.ordenRepository = ordenRepository;
    }

    @Transactional(readOnly = true)
    public List<EquipoDto.Response> listar(String texto, EstadoEquipo estado, Integer idTipo, Integer idUbicacion) {
        return equipoRepository.buscar(texto, estado, idTipo, idUbicacion).stream()
                .map(EquipoDto.Response::desde).toList();
    }

    @Transactional(readOnly = true)
    public EquipoDto.Response obtener(Integer id) {
        return EquipoDto.Response.desde(buscar(id));
    }

    @Transactional
    public EquipoDto.Response crear(EquipoDto.Request request) {
        if (equipoRepository.existsByCodigo(request.codigo())) {
            throw ApiException.conflicto("Ya existe un equipo con ese codigo");
        }
        return guardar(new Equipo(), request);
    }

    @Transactional
    public EquipoDto.Response actualizar(Integer id, EquipoDto.Request request) {
        Equipo equipo = buscar(id);
        if (!equipo.getCodigo().equalsIgnoreCase(request.codigo()) && equipoRepository.existsByCodigo(request.codigo())) {
            throw ApiException.conflicto("Ya existe un equipo con ese codigo");
        }
        return guardar(equipo, request);
    }

    @Transactional
    public void eliminar(Integer id) {
        Equipo equipo = buscar(id);
        if (ordenRepository.countByEquipoIdEquipo(id) > 0) {
            throw ApiException.conflicto("No se puede eliminar: el equipo tiene ordenes de trabajo");
        }
        equipoRepository.delete(equipo);
    }

    /** Copia los datos del formulario al equipo (nuevo o existente) y lo guarda. */
    private EquipoDto.Response guardar(Equipo equipo, EquipoDto.Request r) {
        equipo.setTipoEquipo(tipoRepository.findById(r.idTipoEquipo())
                .orElseThrow(() -> ApiException.noEncontrado("Tipo de equipo no encontrado")));
        equipo.setUbicacion(ubicacionRepository.findById(r.idUbicacion())
                .orElseThrow(() -> ApiException.noEncontrado("Ubicacion no encontrada")));
        equipo.setCodigo(r.codigo().trim());
        equipo.setNombre(r.nombre().trim());
        equipo.setMarca(r.marca());
        equipo.setModelo(r.modelo());
        equipo.setSerie(r.serie());
        equipo.setFechaAdquisicion(r.fechaAdquisicion());
        equipo.setFechaUltimoMantenimiento(r.fechaUltimoMantenimiento());
        equipo.setEstado(r.estado() == null ? EstadoEquipo.OPERATIVO : r.estado());
        return EquipoDto.Response.desde(equipoRepository.save(equipo));
    }

    private Equipo buscar(Integer id) {
        return equipoRepository.findByIdEquipo(id)
                .orElseThrow(() -> ApiException.noEncontrado("Equipo no encontrado"));
    }
}
