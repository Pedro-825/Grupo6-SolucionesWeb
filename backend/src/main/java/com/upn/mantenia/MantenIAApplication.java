package com.upn.mantenia;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.security.servlet.UserDetailsServiceAutoConfiguration;

/**
 * Punto de entrada: arranca Spring Boot en el puerto 8080.
 * Se excluye UserDetailsServiceAutoConfiguration porque el login se valida
 * contra la tabla usuario (AuthService), no con el usuario de prueba de Spring.
 */
@SpringBootApplication(exclude = UserDetailsServiceAutoConfiguration.class)
public class MantenIAApplication {

    public static void main(String[] args) {
        SpringApplication.run(MantenIAApplication.class, args);
    }
}
