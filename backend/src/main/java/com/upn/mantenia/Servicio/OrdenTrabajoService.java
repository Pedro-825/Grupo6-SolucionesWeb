package com.upn.mantenia.Servicio;

import com.upn.mantenia.DTO.CerrarOrdenRequest;
import com.upn.mantenia.DTO.OrdenTrabajoRequest;
import com.upn.mantenia.DTO.OrdenTrabajoResponse;
import com.upn.mantenia.Entidad.*;
import com.upn.mantenia.Excepcion.RecursoNoEncontradoException;
import com.upn.mantenia.Excepcion.ReglaNegocioException;
import com.upn.mantenia.Repositorio.EquipoRepository;
import com.upn.mantenia.Repositorio.OrdenTrabajoRepository;
import com.upn.mantenia.Repositorio.UsuarioRepository;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class OrdenTrabajoService {

    private final OrdenTrabajoRepository ordenTrabajoRepository;
    private final EquipoRepository equipoRepository;
    private final UsuarioRepository usuarioRepository;

    public OrdenTrabajoService(OrdenTrabajoRepository ordenTrabajoRepository,
                               EquipoRepository equipoRepository,
                               UsuarioRepository usuarioRepository) {
        this.ordenTrabajoRepository = ordenTrabajoRepository;
        this.equipoRepository = equipoRepository;
        this.usuarioRepository = usuarioRepository;
    }

    @Transactional(readOnly = true)
    public List<OrdenTrabajoResponse> listar(EstadoOrden estado, Integer idTecnico, String texto) {
        return ordenTrabajoRepository.buscar(estado, idTecnico, texto).stream()
                .map(OrdenTrabajoResponse::desde)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<OrdenTrabajoResponse> porTecnico(Integer idTecnico) {
        return ordenTrabajoRepository.porTecnico(idTecnico).stream()
                .map(OrdenTrabajoResponse::desde)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<OrdenTrabajoResponse> porEquipo(Integer idEquipo) {
        if (!equipoRepository.existsById(idEquipo)) {
            throw new RecursoNoEncontradoException("Equipo no encontrado");
        }
        return ordenTrabajoRepository.porEquipo(idEquipo).stream()
                .map(OrdenTrabajoResponse::desde)
                .toList();
    }

    @Transactional(readOnly = true)
    public OrdenTrabajoResponse obtener(Integer id) {
        return OrdenTrabajoResponse.desde(obtenerEntidad(id));
    }

    @Transactional
    public OrdenTrabajoResponse crear(OrdenTrabajoRequest request) {
        Equipo equipo = equipoRepository.findById(request.idEquipo())
                .orElseThrow(() -> new RecursoNoEncontradoException("Equipo no encontrado"));

        OrdenTrabajo orden = new OrdenTrabajo();
        orden.setEquipo(equipo);
        orden.setDescripcion(request.descripcion().trim());
        orden.setTipo(request.tipo());
        orden.setPrioridad(request.prioridad() == null ? Prioridad.MEDIA : request.prioridad());
        orden.setFechaProgramada(request.fechaProgramada());
        orden.setObservacion(request.observacion());
        orden.setEstado(EstadoOrden.PENDIENTE);
        if (request.idTecnico() != null) {
            orden.setTecnico(validarTecnico(request.idTecnico()));
        }

        orden = ordenTrabajoRepository.save(orden);
        orden.setCodigo(generarCodigo(orden.getIdOrdenTrabajo()));
        return OrdenTrabajoResponse.desde(ordenTrabajoRepository.save(orden));
    }

    @Transactional
    public OrdenTrabajoResponse actualizar(Integer id, OrdenTrabajoRequest request) {
        OrdenTrabajo orden = obtenerEntidad(id);
        if (orden.getEstado() != EstadoOrden.PENDIENTE) {
            throw new ReglaNegocioException("Solo se puede editar una orden PENDIENTE");
        }
        Equipo equipo = equipoRepository.findById(request.idEquipo())
                .orElseThrow(() -> new RecursoNoEncontradoException("Equipo no encontrado"));

        orden.setEquipo(equipo);
        orden.setDescripcion(request.descripcion().trim());
        orden.setTipo(request.tipo());
        orden.setPrioridad(request.prioridad() == null ? Prioridad.MEDIA : request.prioridad());
        orden.setFechaProgramada(request.fechaProgramada());
        orden.setObservacion(request.observacion());
        orden.setTecnico(request.idTecnico() == null ? null : validarTecnico(request.idTecnico()));
        return OrdenTrabajoResponse.desde(ordenTrabajoRepository.save(orden));
    }

    @Transactional
    public OrdenTrabajoResponse iniciar(Integer id, String correo) {
        OrdenTrabajo orden = obtenerEntidad(id);
        if (orden.getEstado() != EstadoOrden.PENDIENTE) {
            throw new ReglaNegocioException("La orden no esta PENDIENTE");
        }
        verificarPuedeOperar(orden, correo);

        orden.setEstado(EstadoOrden.EN_PROCESO);
        Equipo equipo = orden.getEquipo();
        if (equipo.getEstado() != EstadoEquipo.FUERA_DE_SERVICIO) {
            equipo.setEstado(EstadoEquipo.EN_MANTENIMIENTO);
        }
        return OrdenTrabajoResponse.desde(ordenTrabajoRepository.save(orden));
    }

    @Transactional
    public OrdenTrabajoResponse cerrar(Integer id, CerrarOrdenRequest request, String correo) {
        OrdenTrabajo orden = obtenerEntidad(id);
        if (orden.getEstado() != EstadoOrden.EN_PROCESO) {
            throw new ReglaNegocioException("Solo se puede cerrar una orden EN_PROCESO");
        }
        verificarPuedeOperar(orden, correo);

        orden.setEstado(EstadoOrden.CERRADA);
        orden.setFechaCierre(LocalDateTime.now());
        orden.setDiagnostico(request.diagnostico().trim());
        orden.setSolucion(request.solucion().trim());
        orden.setCosto(request.costoManoObra());

        Equipo equipo = orden.getEquipo();
        equipo.setFechaUltimoMantenimiento(LocalDate.now());
        equipo.setEstado(EstadoEquipo.OPERATIVO);

        return OrdenTrabajoResponse.desde(ordenTrabajoRepository.save(orden));
    }

    @Transactional
    public void eliminar(Integer id) {
        OrdenTrabajo orden = obtenerEntidad(id);
        if (orden.getEstado() != EstadoOrden.PENDIENTE) {
            throw new ReglaNegocioException("Solo se puede eliminar una orden PENDIENTE");
        }
        ordenTrabajoRepository.delete(orden);
    }

    private Usuario validarTecnico(Integer idTecnico) {
        Usuario tecnico = usuarioRepository.findById(idTecnico)
                .orElseThrow(() -> new RecursoNoEncontradoException("Tecnico no encontrado"));
        if (tecnico.getRol() != Rol.TECNICO) {
            throw new ReglaNegocioException("El usuario asignado debe tener rol TECNICO");
        }
        if (tecnico.getEstado() != EstadoUsuario.ACTIVO) {
            throw new ReglaNegocioException("El tecnico asignado debe estar ACTIVO");
        }
        return tecnico;
    }

    /** Solo ADMIN o el tecnico asignado pueden iniciar o cerrar una orden. */
    private void verificarPuedeOperar(OrdenTrabajo orden, String correo) {
        Usuario actual = usuarioRepository.findByCorreo(correo)
                .orElseThrow(() -> new RecursoNoEncontradoException("Usuario no encontrado"));

        if (actual.getRol() == Rol.ADMIN) {
            return;
        }
        if (orden.getTecnico() != null && orden.getTecnico().getIdUsuario().equals(actual.getIdUsuario())) {
            return;
        }
        throw new AccessDeniedException("No puedes operar esta orden");
    }

    private String generarCodigo(Integer id) {
        return "OT-" + String.format("%04d", id);
    }

    private OrdenTrabajo obtenerEntidad(Integer id) {
        return ordenTrabajoRepository.findConRelaciones(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("Orden de trabajo no encontrada"));
    }
}
