package com.upn.mantenia;

import org.springframework.boot.builder.SpringApplicationBuilder;
import org.springframework.boot.web.servlet.support.SpringBootServletInitializer;

/**
 * Permite desplegar el proyecto como archivo .war en un Tomcat externo.
 * En local, la aplicacion corre con el Tomcat embebido de Spring Boot.
 */
public class ServletInitializer extends SpringBootServletInitializer {

    @Override
    protected SpringApplicationBuilder configure(SpringApplicationBuilder application) {
        return application.sources(MantenIAApplication.class);
    }
}
