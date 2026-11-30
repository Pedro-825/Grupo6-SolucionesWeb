package com.upn.mantenia.DTO;

import com.upn.mantenia.Entidad.TipoEquipo;
import com.upn.mantenia.Entidad.Ubicacion;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/** Catalogos del sistema: tipos de equipo y ubicaciones. */
public final class CatalogoDto {

    private CatalogoDto() {
    }

    public record TipoRequest(
            @NotBlank(message = "El nombre es obligatorio")
            @Size(max = 80, message = "El nombre no puede superar 80 caracteres")
            String nombre,

            @Size(max = 150, message = "La descripcion no puede superar 150 caracteres")
            String descripcion
    ) {
    }

    public record TipoResponse(Integer idTipoEquipo, String nombre, String descripcion, Boolean activo,
                               long totalEquipos) {
        public static TipoResponse desde(TipoEquipo t, long totalEquipos) {
            return new TipoResponse(t.getIdTipoEquipo(), t.getNombre(), t.getDescripcion(), t.getActivo(), totalEquipos);
        }
    }

    public record UbicacionRequest(
            @NotBlank(message = "El nombre es obligatorio")
            @Size(max = 100, message = "El nombre no puede superar 100 caracteres")
            String nombre,

            @NotBlank(message = "La sede es obligatoria")
            @Size(max = 80, message = "La sede no puede superar 80 caracteres")
            String sede,

            @NotBlank(message = "El piso es obligatorio")
            @Size(max = 20, message = "El piso no puede superar 20 caracteres")
            String piso,

            @Size(max = 150, message = "La referencia no puede superar 150 caracteres")
            String referencia
    ) {
    }

    public record UbicacionResponse(Integer idUbicacion, String nombre, String sede, String piso,
                                    String referencia, Boolean activo, long totalEquipos) {
        public static UbicacionResponse desde(Ubicacion u, long totalEquipos) {
            return new UbicacionResponse(u.getIdUbicacion(), u.getNombre(), u.getSede(), u.getPiso(),
                    u.getReferencia(), u.getActivo(), totalEquipos);
        }
    }

    /** Cuerpo para activar o desactivar un catalogo. */
    public record Activo(@NotNull(message = "El campo activo es obligatorio") Boolean activo) {
    }
}
