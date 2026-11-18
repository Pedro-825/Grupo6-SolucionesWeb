package com.upn.mantenia.Repositorio;

import com.upn.mantenia.Entidad.TipoEquipo;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface TipoEquipoRepository extends JpaRepository<TipoEquipo, Integer> {

    List<TipoEquipo> findAllByOrderByNombreAsc();

    boolean existsByNombreIgnoreCase(String nombre);
}
