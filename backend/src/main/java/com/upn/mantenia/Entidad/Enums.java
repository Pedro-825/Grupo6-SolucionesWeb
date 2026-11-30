package com.upn.mantenia.Entidad;

/**
 * Todos los estados y tipos del sistema en un solo lugar.
 * Se guardan como texto en la BD (@Enumerated STRING).
 */
public final class Enums {

    private Enums() {
    }

    public enum Rol { ADMIN, TECNICO }

    public enum EstadoUsuario { ACTIVO, INACTIVO }

    public enum EstadoEquipo { OPERATIVO, EN_MANTENIMIENTO, FUERA_DE_SERVICIO }

    public enum EstadoOrden { PENDIENTE, EN_PROCESO, CERRADA }

    public enum TipoOrden { PREVENTIVO, CORRECTIVO }

    public enum Prioridad { BAJA, MEDIA, ALTA }
}
