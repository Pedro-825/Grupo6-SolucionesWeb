package com.upn.mantenia.DTO;

import java.time.Instant;
import java.util.Map;

/**
 * Estructura uniforme de error devuelta por la API.
 */
public record ApiError(
        Instant timestamp,
        int status,
        String error,
        String mensaje,
        String path,
        Map<String, String> errores
) {
    public static ApiError de(int status, String error, String mensaje, String path) {
        return new ApiError(Instant.now(), status, error, mensaje, path, null);
    }

    public static ApiError de(int status, String error, String mensaje, String path, Map<String, String> errores) {
        return new ApiError(Instant.now(), status, error, mensaje, path, errores);
    }
}
