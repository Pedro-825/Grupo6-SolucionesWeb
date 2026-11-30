package com.upn.mantenia.Repositorio;

import com.upn.mantenia.Entidad.Enums.EstadoOrden;
import com.upn.mantenia.Entidad.OrdenTrabajo;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface OrdenTrabajoRepository extends JpaRepository<OrdenTrabajo, Integer> {

    /** Busqueda con filtros opcionales. Tambien sirve para "ordenes de un tecnico". */
    @EntityGraph(attributePaths = {"equipo", "tecnico"})
    @Query("""
            SELECT o FROM OrdenTrabajo o
            WHERE (:estado IS NULL OR o.estado = :estado)
              AND (:idTecnico IS NULL OR o.tecnico.idUsuario = :idTecnico)
              AND (:texto IS NULL
                   OR LOWER(o.codigo) LIKE LOWER(CONCAT('%', :texto, '%'))
                   OR LOWER(o.equipo.nombre) LIKE LOWER(CONCAT('%', :texto, '%')))
            ORDER BY o.fechaCreacion DESC
            """)
    List<OrdenTrabajo> buscar(@Param("estado") EstadoOrden estado,
                              @Param("idTecnico") Integer idTecnico,
                              @Param("texto") String texto);

    /** Una orden con su equipo y tecnico ya cargados. */
    @EntityGraph(attributePaths = {"equipo", "tecnico"})
    Optional<OrdenTrabajo> findByIdOrdenTrabajo(Integer idOrdenTrabajo);

    /** Historial de ordenes de un equipo. */
    @EntityGraph(attributePaths = {"equipo", "tecnico"})
    List<OrdenTrabajo> findByEquipoIdEquipoOrderByFechaCreacionDesc(Integer idEquipo);

    long countByEstado(EstadoOrden estado);

    long countByEquipoIdEquipo(Integer idEquipo);

    /** Ordenes abiertas cuya fecha programada ya paso. */
    @Query("SELECT COUNT(o) FROM OrdenTrabajo o WHERE o.estado <> :cerrada AND o.fechaProgramada < :hoy")
    long contarVencidas(@Param("cerrada") EstadoOrden cerrada, @Param("hoy") LocalDate hoy);

    /** Las 5 ordenes abiertas mas atrasadas. */
    @EntityGraph(attributePaths = {"equipo", "tecnico"})
    List<OrdenTrabajo> findTop5ByEstadoNotAndFechaProgramadaBeforeOrderByFechaProgramadaAsc(EstadoOrden cerrada, LocalDate hoy);

    @EntityGraph(attributePaths = {"equipo", "tecnico"})
    List<OrdenTrabajo> findTop5ByOrderByFechaCreacionDesc();

    /** Suma de costos de las ordenes cerradas desde una fecha. */
    @Query("""
            SELECT COALESCE(SUM(o.costo), 0) FROM OrdenTrabajo o
            WHERE o.estado = :cerrada AND o.fechaCierre >= :desde
            """)
    BigDecimal sumarCostos(@Param("cerrada") EstadoOrden cerrada, @Param("desde") LocalDateTime desde);

    /** Filas [idTecnico, cantidad de ordenes abiertas]. */
    @Query("""
            SELECT o.tecnico.idUsuario, COUNT(o) FROM OrdenTrabajo o
            WHERE o.tecnico IS NOT NULL AND o.estado <> :cerrada
            GROUP BY o.tecnico.idUsuario
            """)
    List<Object[]> contarAbiertasPorTecnico(@Param("cerrada") EstadoOrden cerrada);
}
