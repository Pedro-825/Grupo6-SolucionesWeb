package com.upn.mantenia.Servicio;

import com.upn.mantenia.Entidad.EstadoUsuario;
import com.upn.mantenia.Entidad.Rol;
import com.upn.mantenia.Entidad.Usuario;
import com.upn.mantenia.Repositorio.UsuarioRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

/**
 * Salvaguarda: si la tabla usuario esta vacia (no se ejecuto el SQL),
 * crea un ADMIN por defecto para que el sistema no quede inaccesible.
 */
@Component
public class DatosIniciales implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(DatosIniciales.class);

    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;

    public DatosIniciales(UsuarioRepository usuarioRepository, PasswordEncoder passwordEncoder) {
        this.usuarioRepository = usuarioRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(String... args) {
        if (usuarioRepository.count() == 0) {
            Usuario admin = new Usuario();
            admin.setCodigoUpn("N00001");
            admin.setNombre("Patricia Uceda");
            admin.setCorreo("patricia.uceda@mantenia.pe");
            admin.setPassword(passwordEncoder.encode("Admin123*"));
            admin.setRol(Rol.ADMIN);
            admin.setEstado(EstadoUsuario.ACTIVO);
            usuarioRepository.save(admin);

            log.warn("No se encontro la tabla usuario con datos. Se creo un ADMIN por defecto:");
            log.warn("  correo: patricia.uceda@mantenia.pe / password: Admin123*");
        }
    }
}
