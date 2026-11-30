package com.upn.mantenia.Excepcion;

import org.springframework.http.HttpStatus;

/**
 * Unica excepcion de negocio del sistema. Cada metodo estatico crea el error
 * con el codigo HTTP que corresponde (404, 409 o 401).
 */
public class ApiException extends RuntimeException {

    private final HttpStatus status;

    private ApiException(HttpStatus status, String mensaje) {
        super(mensaje);
        this.status = status;
    }

    public HttpStatus getStatus() { return status; }

    /** 404: el registro buscado no existe. */
    public static ApiException noEncontrado(String mensaje) { return new ApiException(HttpStatus.NOT_FOUND, mensaje); }

    /** 409: se incumple una regla de negocio (duplicado, estado invalido...). */
    public static ApiException conflicto(String mensaje) { return new ApiException(HttpStatus.CONFLICT, mensaje); }

    /** 401: credenciales incorrectas. */
    public static ApiException noAutorizado(String mensaje) { return new ApiException(HttpStatus.UNAUTHORIZED, mensaje); }
}
