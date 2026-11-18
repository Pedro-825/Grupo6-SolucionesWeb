package com.upn.mantenia.Excepcion;

/**
 * Se lanza cuando el login falla. Se mapea a HTTP 401.
 */
public class CredencialesInvalidasException extends RuntimeException {

    public CredencialesInvalidasException(String mensaje) {
        super(mensaje);
    }
}
