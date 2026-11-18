package com.upn.mantenia;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Clase principal de la aplicacion MantenIA.
 * Arranca Spring Boot y levanta el servidor embebido en el puerto 8080.
 */
@SpringBootApplication
public class MantenIAApplication {

    public static void main(String[] args) {
        SpringApplication.run(MantenIAApplication.class, args);
    }
}
