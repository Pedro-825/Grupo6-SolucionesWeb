package com.upn.mantenia.Repositorio;

import com.upn.mantenia.Entidad.Ubicacion;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface UbicacionRepository extends JpaRepository<Ubicacion, Integer> {

    List<Ubicacion> findAllByOrderByNombreAsc();
}
