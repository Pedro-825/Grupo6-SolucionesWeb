package com.upn.mantenia.Excepcion;

/**
 * Se lanza cuando un recurso no existe. Se mapea a HTTP 404.
 */
public class RecursoNoEncontradoException extends RuntimeException {

    public RecursoNoEncontradoException(String mensaje) {
        super(mensaje);
    }
}
