package com.upn.mantenia.Repositorio;

import com.upn.mantenia.Entidad.Enums.EstadoEquipo;
import com.upn.mantenia.Entidad.Equipo;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface EquipoRepository extends JpaRepository<Equipo, Integer> {

    boolean existsByCodigo(String codigo);

    long countByEstado(EstadoEquipo estado);

    long countByTipoEquipoIdTipoEquipo(Integer idTipoEquipo);

    long countByUbicacionIdUbicacion(Integer idUbicacion);

    /** Busqueda con filtros opcionales (si un filtro es null, se ignora). */
    @EntityGraph(attributePaths = {"tipoEquipo", "ubicacion"})
    @Query("""
            SELECT e FROM Equipo e
            WHERE (:texto IS NULL
                   OR LOWER(e.codigo) LIKE LOWER(CONCAT('%', :texto, '%'))
                   OR LOWER(e.nombre) LIKE LOWER(CONCAT('%', :texto, '%'))
                   OR LOWER(e.marca) LIKE LOWER(CONCAT('%', :texto, '%')))
              AND (:estado IS NULL OR e.estado = :estado)
              AND (:idTipo IS NULL OR e.tipoEquipo.idTipoEquipo = :idTipo)
              AND (:idUbicacion IS NULL OR e.ubicacion.idUbicacion = :idUbicacion)
            ORDER BY e.codigo
            """)
    List<Equipo> buscar(@Param("texto") String texto,
                        @Param("estado") EstadoEquipo estado,
                        @Param("idTipo") Integer idTipo,
                        @Param("idUbicacion") Integer idUbicacion);

    /** Un equipo con su tipo y ubicacion ya cargados. */
    @EntityGraph(attributePaths = {"tipoEquipo", "ubicacion"})
    Optional<Equipo> findByIdEquipo(Integer idEquipo);

    /** Filas [idTipoEquipo, cantidad de equipos]. */
    @Query("SELECT e.tipoEquipo.idTipoEquipo, COUNT(e) FROM Equipo e GROUP BY e.tipoEquipo.idTipoEquipo")
    List<Object[]> contarPorTipo();

    /** Filas [idUbicacion, cantidad de equipos]. */
    @Query("SELECT e.ubicacion.idUbicacion, COUNT(e) FROM Equipo e GROUP BY e.ubicacion.idUbicacion")
    List<Object[]> contarPorUbicacion();
}
