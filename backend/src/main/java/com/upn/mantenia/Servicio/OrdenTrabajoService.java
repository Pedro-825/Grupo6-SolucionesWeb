package com.upn.mantenia.Servicio;

import com.upn.mantenia.DTO.OrdenDto;
import com.upn.mantenia.Entidad.Enums.*;
import com.upn.mantenia.Entidad.Equipo;
import com.upn.mantenia.Entidad.OrdenTrabajo;
import com.upn.mantenia.Entidad.Usuario;
import com.upn.mantenia.Excepcion.ApiException;
import com.upn.mantenia.Repositorio.EquipoRepository;
import com.upn.mantenia.Repositorio.OrdenTrabajoRepository;
import com.upn.mantenia.Repositorio.UsuarioRepository;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

/**
 * Ciclo de vida de una orden: PENDIENTE -> (iniciar) EN_PROCESO -> (cerrar) CERRADA.
 * Al iniciar, el equipo pasa a EN_MANTENIMIENTO; al cerrar, vuelve a OPERATIVO.
 */
@Service
public class OrdenTrabajoService {

    private final OrdenTrabajoRepository ordenRepository;
    private final EquipoRepository equipoRepository;
    private final UsuarioRepository usuarioRepository;

    public OrdenTrabajoService(OrdenTrabajoRepository ordenRepository, EquipoRepository equipoRepository,
                               UsuarioRepository usuarioRepository) {
        this.ordenRepository = ordenRepository;
        this.equipoRepository = equipoRepository;
        this.usuarioRepository = usuarioRepository;
    }

    @Transactional(readOnly = true)
    public List<OrdenDto.Response> listar(EstadoOrden estado, Integer idTecnico, String texto) {
        return ordenRepository.buscar(estado, idTecnico, texto).stream().map(OrdenDto.Response::desde).toList();
    }

    /** Ordenes asignadas al usuario que esta logueado. */
    @Transactional(readOnly = true)
    public List<OrdenDto.Response> misOrdenes(String correo) {
        return listar(null, usuarioActual(correo).getIdUsuario(), null);
    }

    @Transactional(readOnly = true)
    public List<OrdenDto.Response> porEquipo(Integer idEquipo) {
        if (!equipoRepository.existsById(idEquipo)) {
            throw ApiException.noEncontrado("Equipo no encontrado");
        }
        return ordenRepository.findByEquipoIdEquipoOrderByFechaCreacionDesc(idEquipo).stream()
                .map(OrdenDto.Response::desde).toList();
    }

    @Transactional(readOnly = true)
    public OrdenDto.Response obtener(Integer id) {
        return OrdenDto.Response.desde(buscar(id));
    }

    @Transactional
    public OrdenDto.Response crear(OrdenDto.Request request) {
        OrdenTrabajo orden = new OrdenTrabajo();
        aplicar(orden, request);
        // El codigo (OT-0001...) se arma con el id, que recien existe despues de guardar.
        // Como "codigo" no admite NULL, se guarda primero con uno temporal.
        orden.setCodigo("TMP-" + UUID.randomUUID().toString().substring(0, 8));
        orden = ordenRepository.save(orden);
        orden.setCodigo(String.format("OT-%04d", orden.getIdOrdenTrabajo()));
        return OrdenDto.Response.desde(ordenRepository.save(orden));
    }

    @Transactional
    public OrdenDto.Response actualizar(Integer id, OrdenDto.Request request) {
        OrdenTrabajo orden = buscar(id);
        if (orden.getEstado() != EstadoOrden.PENDIENTE) {
            throw ApiException.conflicto("Solo se puede editar una orden PENDIENTE");
        }
        aplicar(orden, request);
        return OrdenDto.Response.desde(ordenRepository.save(orden));
    }

    @Transactional
    public OrdenDto.Response iniciar(Integer id, String correo) {
        OrdenTrabajo orden = buscar(id);
        if (orden.getEstado() != EstadoOrden.PENDIENTE) {
            throw ApiException.conflicto("La orden no esta PENDIENTE");
        }
        verificarPuedeOperar(orden, correo);

        orden.setEstado(EstadoOrden.EN_PROCESO);
        if (orden.getEquipo().getEstado() != EstadoEquipo.FUERA_DE_SERVICIO) {
            orden.getEquipo().setEstado(EstadoEquipo.EN_MANTENIMIENTO);
        }
        return OrdenDto.Response.desde(ordenRepository.save(orden));
    }

    @Transactional
    public OrdenDto.Response cerrar(Integer id, OrdenDto.Cerrar request, String correo) {
        OrdenTrabajo orden = buscar(id);
        if (orden.getEstado() != EstadoOrden.EN_PROCESO) {
            throw ApiException.conflicto("Solo se puede cerrar una orden EN_PROCESO");
        }
        verificarPuedeOperar(orden, correo);

        orden.setEstado(EstadoOrden.CERRADA);
        orden.setFechaCierre(LocalDateTime.now());
        orden.setDiagnostico(request.diagnostico().trim());
        orden.setSolucion(request.solucion().trim());
        orden.setCosto(request.costoManoObra());

        orden.getEquipo().setFechaUltimoMantenimiento(LocalDate.now());
        orden.getEquipo().setEstado(EstadoEquipo.OPERATIVO);
        return OrdenDto.Response.desde(ordenRepository.save(orden));
    }

    @Transactional
    public void eliminar(Integer id) {
        OrdenTrabajo orden = buscar(id);
        if (orden.getEstado() != EstadoOrden.PENDIENTE) {
            throw ApiException.conflicto("Solo se puede eliminar una orden PENDIENTE");
        }
        ordenRepository.delete(orden);
    }

    /** Copia los datos del formulario a la orden (nueva o existente). */
    private void aplicar(OrdenTrabajo orden, OrdenDto.Request r) {
        Equipo equipo = equipoRepository.findById(r.idEquipo())
                .orElseThrow(() -> ApiException.noEncontrado("Equipo no encontrado"));
        orden.setEquipo(equipo);
        orden.setTecnico(r.idTecnico() == null ? null : validarTecnico(r.idTecnico()));
        orden.setDescripcion(r.descripcion().trim());
        orden.setTipo(r.tipo());
        orden.setPrioridad(r.prioridad() == null ? Prioridad.MEDIA : r.prioridad());
        orden.setFechaProgramada(r.fechaProgramada());
        orden.setObservacion(r.observacion());
    }

    private Usuario validarTecnico(Integer idTecnico) {
        Usuario tecnico = usuarioRepository.findById(idTecnico)
                .orElseThrow(() -> ApiException.noEncontrado("Tecnico no encontrado"));
        if (tecnico.getRol() != Rol.TECNICO || tecnico.getEstado() != EstadoUsuario.ACTIVO) {
            throw ApiException.conflicto("El usuario asignado debe ser un TECNICO activo");
        }
        return tecnico;
    }

    /** Solo un ADMIN o el tecnico asignado pueden iniciar o cerrar la orden. */
    private void verificarPuedeOperar(OrdenTrabajo orden, String correo) {
        Usuario actual = usuarioActual(correo);
        boolean esAsignado = orden.getTecnico() != null
                && orden.getTecnico().getIdUsuario().equals(actual.getIdUsuario());
        if (actual.getRol() != Rol.ADMIN && !esAsignado) {
            throw new AccessDeniedException("No puedes operar esta orden");
        }
    }

    private Usuario usuarioActual(String correo) {
        return usuarioRepository.findByCorreo(correo)
                .orElseThrow(() -> ApiException.noEncontrado("Usuario no encontrado"));
    }

    private OrdenTrabajo buscar(Integer id) {
        return ordenRepository.findByIdOrdenTrabajo(id)
                .orElseThrow(() -> ApiException.noEncontrado("Orden de trabajo no encontrada"));
    }
}
