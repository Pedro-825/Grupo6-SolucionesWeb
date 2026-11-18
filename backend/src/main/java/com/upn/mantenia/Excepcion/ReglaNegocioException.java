package com.upn.mantenia.Excepcion;

/**
 * Se lanza cuando se incumple una regla de negocio. Se mapea a HTTP 409.
 */
public class ReglaNegocioException extends RuntimeException {

    public ReglaNegocioException(String mensaje) {
        super(mensaje);
    }
}
