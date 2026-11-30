package com.upn.mantenia.Repositorio;

import com.upn.mantenia.Entidad.Enums.EstadoUsuario;
import com.upn.mantenia.Entidad.Enums.Rol;
import com.upn.mantenia.Entidad.Usuario;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface UsuarioRepository extends JpaRepository<Usuario, Integer> {

    Optional<Usuario> findByCorreo(String correo);

    boolean existsByCorreo(String correo);

    boolean existsByCodigoUpn(String codigoUpn);

    List<Usuario> findByRolAndEstadoOrderByNombreAsc(Rol rol, EstadoUsuario estado);

    long countByRolAndEstado(Rol rol, EstadoUsuario estado);
}
