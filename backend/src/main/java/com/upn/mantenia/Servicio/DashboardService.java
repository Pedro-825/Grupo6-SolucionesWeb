package com.upn.mantenia.Servicio;

import com.upn.mantenia.DTO.DashboardDto.Conteo;
import com.upn.mantenia.DTO.DashboardDto.Resumen;
import com.upn.mantenia.DTO.OrdenDto;
import com.upn.mantenia.Entidad.Enums.EstadoEquipo;
import com.upn.mantenia.Entidad.Enums.EstadoOrden;
import com.upn.mantenia.Repositorio.EquipoRepository;
import com.upn.mantenia.Repositorio.OrdenTrabajoRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;

/** Arma el resumen del dashboard consultando la BD en cada peticion. */
@Service
public class DashboardService {

    private final EquipoRepository equipoRepository;
    private final OrdenTrabajoRepository ordenRepository;

    public DashboardService(EquipoRepository equipoRepository, OrdenTrabajoRepository ordenRepository) {
        this.equipoRepository = equipoRepository;
        this.ordenRepository = ordenRepository;
    }

    @Transactional(readOnly = true)
    public Resumen resumen() {
        LocalDate hoy = LocalDate.now();

        // Un conteo por cada estado posible: asi el grafico siempre muestra los 3 estados, aunque sean 0.
        List<Conteo> equiposPorEstado = Arrays.stream(EstadoEquipo.values())
                .map(e -> new Conteo(e.name(), equipoRepository.countByEstado(e))).toList();
        List<Conteo> ordenesPorEstado = Arrays.stream(EstadoOrden.values())
                .map(e -> new Conteo(e.name(), ordenRepository.countByEstado(e))).toList();

        long abiertas = ordenesPorEstado.stream()
                .filter(c -> !c.estado().equals(EstadoOrden.CERRADA.name()))
                .mapToLong(Conteo::total).sum();

        LocalDateTime inicioMes = hoy.withDayOfMonth(1).atStartOfDay();
        LocalDateTime desdeSiempre = LocalDate.EPOCH.atStartOfDay();

        return new Resumen(
                equipoRepository.count(),
                equipoRepository.countByEstado(EstadoEquipo.OPERATIVO),
                abiertas,
                ordenRepository.contarVencidas(EstadoOrden.CERRADA, hoy),
                ordenRepository.sumarCostos(EstadoOrden.CERRADA, inicioMes),
                ordenRepository.sumarCostos(EstadoOrden.CERRADA, desdeSiempre),
                equiposPorEstado,
                ordenesPorEstado,
                ordenRepository.findTop5ByEstadoNotAndFechaProgramadaBeforeOrderByFechaProgramadaAsc(EstadoOrden.CERRADA, hoy)
                        .stream().map(OrdenDto.Response::desde).toList(),
                ordenRepository.findTop5ByOrderByFechaCreacionDesc()
                        .stream().map(OrdenDto.Response::desde).toList());
    }
}
