package com.upn.mantenia.Servicio;

import com.upn.mantenia.DTO.UsuarioDto;
import com.upn.mantenia.Entidad.Enums.EstadoOrden;
import com.upn.mantenia.Entidad.Enums.EstadoUsuario;
import com.upn.mantenia.Entidad.Enums.Rol;
import com.upn.mantenia.Entidad.Usuario;
import com.upn.mantenia.Excepcion.ApiException;
import com.upn.mantenia.Repositorio.OrdenTrabajoRepository;
import com.upn.mantenia.Repositorio.UsuarioRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class UsuarioService {

    private final UsuarioRepository usuarioRepository;
    private final OrdenTrabajoRepository ordenRepository;
    private final PasswordEncoder passwordEncoder;

    public UsuarioService(UsuarioRepository usuarioRepository, OrdenTrabajoRepository ordenRepository,
                          PasswordEncoder passwordEncoder) {
        this.usuarioRepository = usuarioRepository;
        this.ordenRepository = ordenRepository;
        this.passwordEncoder = passwordEncoder;
    }

    /** Todos los usuarios, con la cantidad de ordenes abiertas que tiene cada uno. */
    @Transactional(readOnly = true)
    public List<UsuarioDto.Response> listar() {
        Map<Integer, Long> abiertas = new HashMap<>();
        for (Object[] fila : ordenRepository.contarAbiertasPorTecnico(EstadoOrden.CERRADA)) {
            abiertas.put((Integer) fila[0], (Long) fila[1]);
        }
        return usuarioRepository.findAll().stream()
                .map(u -> UsuarioDto.Response.desde(u, abiertas.getOrDefault(u.getIdUsuario(), 0L))).toList();
    }

    @Transactional(readOnly = true)
    public List<UsuarioDto.Response> tecnicosActivos() {
        return usuarioRepository.findByRolAndEstadoOrderByNombreAsc(Rol.TECNICO, EstadoUsuario.ACTIVO).stream()
                .map(UsuarioDto.Response::desde).toList();
    }

    @Transactional(readOnly = true)
    public UsuarioDto.Response obtener(Integer id) {
        return UsuarioDto.Response.desde(buscar(id));
    }

    @Transactional
    public UsuarioDto.Response crear(UsuarioDto.Request r) {
        if (r.password() == null || r.password().isBlank()) {
            throw ApiException.conflicto("La contrasena es obligatoria al crear un usuario");
        }
        if (usuarioRepository.existsByCorreo(r.correo())) {
            throw ApiException.conflicto("Ya existe un usuario con ese correo");
        }
        if (usuarioRepository.existsByCodigoUpn(r.codigoUpn())) {
            throw ApiException.conflicto("Ya existe un usuario con ese codigo UPN");
        }
        Usuario usuario = new Usuario();
        usuario.setPassword(passwordEncoder.encode(r.password()));
        return guardar(usuario, r, r.estado() == null ? EstadoUsuario.ACTIVO : r.estado());
    }

    @Transactional
    public UsuarioDto.Response actualizar(Integer id, UsuarioDto.Request r) {
        Usuario usuario = buscar(id);
        if (!usuario.getCorreo().equalsIgnoreCase(r.correo()) && usuarioRepository.existsByCorreo(r.correo())) {
            throw ApiException.conflicto("Ya existe un usuario con ese correo");
        }
        if (!usuario.getCodigoUpn().equalsIgnoreCase(r.codigoUpn()) && usuarioRepository.existsByCodigoUpn(r.codigoUpn())) {
            throw ApiException.conflicto("Ya existe un usuario con ese codigo UPN");
        }
        EstadoUsuario nuevoEstado = r.estado() == null ? usuario.getEstado() : r.estado();
        boolean dejaDeSerAdminActivo = esAdminActivo(usuario) && (r.rol() != Rol.ADMIN || nuevoEstado != EstadoUsuario.ACTIVO);
        if (dejaDeSerAdminActivo) {
            exigirOtroAdminActivo();
        }
        if (r.password() != null && !r.password().isBlank()) {
            usuario.setPassword(passwordEncoder.encode(r.password()));
        }
        return guardar(usuario, r, nuevoEstado);
    }

    @Transactional
    public UsuarioDto.Response cambiarEstado(Integer id, EstadoUsuario estado, String correoActual) {
        Usuario usuario = buscar(id);
        if (estado == EstadoUsuario.INACTIVO) {
            if (usuario.getCorreo().equalsIgnoreCase(correoActual)) {
                throw ApiException.conflicto("No puedes desactivar tu propia cuenta");
            }
            if (esAdminActivo(usuario)) {
                exigirOtroAdminActivo();
            }
        }
        usuario.setEstado(estado);
        return UsuarioDto.Response.desde(usuarioRepository.save(usuario));
    }

    private UsuarioDto.Response guardar(Usuario usuario, UsuarioDto.Request r, EstadoUsuario estado) {
        usuario.setCodigoUpn(r.codigoUpn().trim());
        usuario.setNombre(r.nombre().trim());
        usuario.setCorreo(r.correo().trim());
        usuario.setRol(r.rol());
        usuario.setEstado(estado);
        return UsuarioDto.Response.desde(usuarioRepository.save(usuario));
    }

    private boolean esAdminActivo(Usuario u) {
        return u.getRol() == Rol.ADMIN && u.getEstado() == EstadoUsuario.ACTIVO;
    }

    /** Evita dejar el sistema sin ningun ADMIN activo. */
    private void exigirOtroAdminActivo() {
        if (usuarioRepository.countByRolAndEstado(Rol.ADMIN, EstadoUsuario.ACTIVO) <= 1) {
            throw ApiException.conflicto("Debe existir al menos un ADMIN activo");
        }
    }

    private Usuario buscar(Integer id) {
        return usuarioRepository.findById(id)
                .orElseThrow(() -> ApiException.noEncontrado("Usuario no encontrado"));
    }
}
