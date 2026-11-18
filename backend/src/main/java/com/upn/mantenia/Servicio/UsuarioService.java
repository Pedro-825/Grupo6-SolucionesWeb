package com.upn.mantenia.Servicio;

import com.upn.mantenia.DTO.UsuarioRequest;
import com.upn.mantenia.DTO.UsuarioResponse;
import com.upn.mantenia.Entidad.EstadoUsuario;
import com.upn.mantenia.Entidad.Rol;
import com.upn.mantenia.Entidad.Usuario;
import com.upn.mantenia.Excepcion.RecursoNoEncontradoException;
import com.upn.mantenia.Excepcion.ReglaNegocioException;
import com.upn.mantenia.Repositorio.UsuarioRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class UsuarioService {

    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;

    public UsuarioService(UsuarioRepository usuarioRepository, PasswordEncoder passwordEncoder) {
        this.usuarioRepository = usuarioRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional(readOnly = true)
    public List<UsuarioResponse> listar() {
        return usuarioRepository.findAll().stream()
                .map(UsuarioResponse::desde)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<UsuarioResponse> listarTecnicosActivos() {
        return usuarioRepository.findByRolAndEstadoOrderByNombreAsc(Rol.TECNICO, EstadoUsuario.ACTIVO).stream()
                .map(UsuarioResponse::desde)
                .toList();
    }

    @Transactional(readOnly = true)
    public UsuarioResponse obtener(Integer id) {
        return UsuarioResponse.desde(obtenerEntidad(id));
    }

    @Transactional
    public UsuarioResponse crear(UsuarioRequest request) {
        if (request.password() == null || request.password().isBlank()) {
            throw new ReglaNegocioException("La contrasena es obligatoria al crear un usuario");
        }
        if (usuarioRepository.existsByCorreo(request.correo())) {
            throw new ReglaNegocioException("Ya existe un usuario con ese correo");
        }
        if (usuarioRepository.existsByCodigoUpn(request.codigoUpn())) {
            throw new ReglaNegocioException("Ya existe un usuario con ese codigo UPN");
        }

        Usuario usuario = new Usuario();
        usuario.setCodigoUpn(request.codigoUpn().trim());
        usuario.setNombre(request.nombre().trim());
        usuario.setCorreo(request.correo().trim());
        usuario.setPassword(passwordEncoder.encode(request.password()));
        usuario.setRol(request.rol());
        usuario.setEstado(request.estado() == null ? EstadoUsuario.ACTIVO : request.estado());
        return UsuarioResponse.desde(usuarioRepository.save(usuario));
    }

    @Transactional
    public UsuarioResponse actualizar(Integer id, UsuarioRequest request) {
        Usuario usuario = obtenerEntidad(id);

        if (!usuario.getCorreo().equalsIgnoreCase(request.correo())
                && usuarioRepository.existsByCorreo(request.correo())) {
            throw new ReglaNegocioException("Ya existe un usuario con ese correo");
        }
        if (!usuario.getCodigoUpn().equalsIgnoreCase(request.codigoUpn())
                && usuarioRepository.existsByCodigoUpn(request.codigoUpn())) {
            throw new ReglaNegocioException("Ya existe un usuario con ese codigo UPN");
        }

        // Evita dejar el sistema sin al menos un ADMIN activo.
        EstadoUsuario nuevoEstado = request.estado() == null ? usuario.getEstado() : request.estado();
        if (usuario.getRol() == Rol.ADMIN && (request.rol() != Rol.ADMIN || nuevoEstado != EstadoUsuario.ACTIVO)) {
            long adminsActivos = usuarioRepository.countByRolAndEstado(Rol.ADMIN, EstadoUsuario.ACTIVO);
            if (adminsActivos <= 1) {
                throw new ReglaNegocioException("Debe existir al menos un ADMIN activo");
            }
        }

        usuario.setCodigoUpn(request.codigoUpn().trim());
        usuario.setNombre(request.nombre().trim());
        usuario.setCorreo(request.correo().trim());
        usuario.setRol(request.rol());
        usuario.setEstado(nuevoEstado);
        if (request.password() != null && !request.password().isBlank()) {
            usuario.setPassword(passwordEncoder.encode(request.password()));
        }
        return UsuarioResponse.desde(usuarioRepository.save(usuario));
    }

    @Transactional
    public UsuarioResponse cambiarEstado(Integer id, EstadoUsuario estado, String correoActual) {
        Usuario usuario = obtenerEntidad(id);

        if (usuario.getCorreo().equalsIgnoreCase(correoActual)) {
            throw new ReglaNegocioException("No puedes desactivar tu propia cuenta");
        }
        if (usuario.getRol() == Rol.ADMIN && estado == EstadoUsuario.INACTIVO) {
            long adminsActivos = usuarioRepository.countByRolAndEstado(Rol.ADMIN, EstadoUsuario.ACTIVO);
            if (adminsActivos <= 1) {
                throw new ReglaNegocioException("Debe existir al menos un ADMIN activo");
            }
        }
        usuario.setEstado(estado);
        return UsuarioResponse.desde(usuarioRepository.save(usuario));
    }

    private Usuario obtenerEntidad(Integer id) {
        return usuarioRepository.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("Usuario no encontrado"));
    }
}
