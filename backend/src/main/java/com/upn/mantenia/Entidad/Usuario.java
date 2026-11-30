package com.upn.mantenia.Entidad;

import com.upn.mantenia.Entidad.Enums.EstadoUsuario;
import com.upn.mantenia.Entidad.Enums.Rol;
import jakarta.persistence.*;

/** Usuario del sistema (ADMIN o TECNICO). Inicia sesion con su correo. */
@Entity
@Table(name = "usuario")
public class Usuario {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_usuario")
    private Integer idUsuario;

    @Column(name = "codigo_upn", nullable = false, unique = true, length = 20)
    private String codigoUpn;

    @Column(name = "nombre", nullable = false, length = 100)
    private String nombre;

    @Column(name = "correo", nullable = false, unique = true, length = 120)
    private String correo;

    @Column(name = "password", nullable = false, length = 100)
    private String password;

    @Enumerated(EnumType.STRING)
    @Column(name = "rol", nullable = false, length = 20)
    private Rol rol;

    @Enumerated(EnumType.STRING)
    @Column(name = "estado", nullable = false, length = 15)
    private EstadoUsuario estado = EstadoUsuario.ACTIVO;

    public Integer getIdUsuario() { return idUsuario; }
    public String getCodigoUpn() { return codigoUpn; }
    public void setCodigoUpn(String codigoUpn) { this.codigoUpn = codigoUpn; }
    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }
    public String getCorreo() { return correo; }
    public void setCorreo(String correo) { this.correo = correo; }
    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }
    public Rol getRol() { return rol; }
    public void setRol(Rol rol) { this.rol = rol; }
    public EstadoUsuario getEstado() { return estado; }
    public void setEstado(EstadoUsuario estado) { this.estado = estado; }
}
