package com.upn.mantenia.Repositorio;

import com.upn.mantenia.Entidad.Equipo;
import com.upn.mantenia.Entidad.EstadoEquipo;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface EquipoRepository extends JpaRepository<Equipo, Integer> {

    boolean existsByCodigo(String codigo);

    long countByTipoEquipoIdTipoEquipo(Integer idTipoEquipo);

    long countByUbicacionIdUbicacion(Integer idUbicacion);

    long countByEstado(EstadoEquipo estado);

    /**
     * Busqueda con filtros opcionales. JPQL con parametros nombrados y
     * EntityGraph para traer tipo y ubicacion sin N+1.
     */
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

    @EntityGraph(attributePaths = {"tipoEquipo", "ubicacion"})
    @Query("SELECT e FROM Equipo e WHERE e.idEquipo = :id")
    Optional<Equipo> findConRelaciones(@Param("id") Integer id);
}
