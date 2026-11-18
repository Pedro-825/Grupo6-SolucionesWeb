package com.upn.mantenia.Repositorio;

import com.upn.mantenia.Entidad.EstadoOrden;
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

    /**
     * Busqueda de ordenes con filtros opcionales y relaciones cargadas.
     */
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

    /** Ordenes de un tecnico concreto. */
    @EntityGraph(attributePaths = {"equipo", "tecnico"})
    @Query("SELECT o FROM OrdenTrabajo o WHERE o.tecnico.idUsuario = :idTecnico ORDER BY o.fechaCreacion DESC")
    List<OrdenTrabajo> porTecnico(@Param("idTecnico") Integer idTecnico);

    @EntityGraph(attributePaths = {"equipo", "tecnico"})
    @Query("SELECT o FROM OrdenTrabajo o WHERE o.idOrdenTrabajo = :id")
    Optional<OrdenTrabajo> findConRelaciones(@Param("id") Integer id);

    /** Ordenes de un equipo concreto (historial). */
    @EntityGraph(attributePaths = {"equipo", "tecnico"})
    @Query("SELECT o FROM OrdenTrabajo o WHERE o.equipo.idEquipo = :idEquipo ORDER BY o.fechaCreacion DESC")
    List<OrdenTrabajo> porEquipo(@Param("idEquipo") Integer idEquipo);

    long countByEstadoIn(List<EstadoOrden> estados);

    long countByEquipoIdEquipo(Integer idEquipo);

    /** Conteo de ordenes por estado para el dashboard. */
    @Query("SELECT o.estado, COUNT(o) FROM OrdenTrabajo o GROUP BY o.estado")
    List<Object[]> contarPorEstado();

    /** Ordenes vencidas: abiertas con fecha programada anterior a hoy. */
    @Query("SELECT COUNT(o) FROM OrdenTrabajo o WHERE o.estado IN :estados AND o.fechaProgramada < :hoy")
    long contarVencidas(@Param("estados") List<EstadoOrden> estados, @Param("hoy") LocalDate hoy);

    /** Suma de costos de ordenes cerradas en un rango de fechas. */
    @Query("SELECT COALESCE(SUM(o.costo), 0) FROM OrdenTrabajo o WHERE o.estado = :estado AND o.fechaCierre BETWEEN :desde AND :hasta")
    BigDecimal sumarCostoEntre(@Param("estado") EstadoOrden estado,
                               @Param("desde") LocalDateTime desde,
                               @Param("hasta") LocalDateTime hasta);

    List<OrdenTrabajo> findTop5ByOrderByFechaCreacionDesc();
}
