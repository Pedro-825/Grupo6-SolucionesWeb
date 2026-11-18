package com.upn.mantenia.Entidad;

import jakarta.persistence.*;

/**
 * Ubicacion fisica donde se encuentra un equipo (sede, piso, ambiente).
 */
@Entity
@Table(name = "ubicacion")
public class Ubicacion {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_ubicacion")
    private Integer idUbicacion;

    @Column(name = "nombre", nullable = false, length = 100)
    private String nombre;

    @Column(name = "sede", nullable = false, length = 80)
    private String sede;

    @Column(name = "piso", nullable = false, length = 20)
    private String piso;

    @Column(name = "referencia", length = 150)
    private String referencia;

    @Column(name = "activo", nullable = false)
    private Boolean activo = true;

    public Integer getIdUbicacion() {
        return idUbicacion;
    }

    public void setIdUbicacion(Integer idUbicacion) {
        this.idUbicacion = idUbicacion;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public String getSede() {
        return sede;
    }

    public void setSede(String sede) {
        this.sede = sede;
    }

    public String getPiso() {
        return piso;
    }

    public void setPiso(String piso) {
        this.piso = piso;
    }

    public String getReferencia() {
        return referencia;
    }

    public void setReferencia(String referencia) {
        this.referencia = referencia;
    }

    public Boolean getActivo() {
        return activo;
    }

    public void setActivo(Boolean activo) {
        this.activo = activo;
    }
}
