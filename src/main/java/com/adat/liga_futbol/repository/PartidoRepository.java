package com.adat.liga_futbol.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.adat.liga_futbol.dto.EstadisticasEquipo;
import com.adat.liga_futbol.model.EstadoPartido;
import com.adat.liga_futbol.model.Partido;

public interface PartidoRepository extends JpaRepository<Partido, Long> {
    // IA
    @Query("""
        SELECT new com.adat.liga_futbol.dto.EstadisticasEquipo(
            p.equipo_local.id,
            p.equipo_local.nombre,
            SUM(CASE WHEN p.golesLocal > p.golesVisitante THEN 1L ELSE 0L END),
            SUM(CASE WHEN p.golesLocal = p.golesVisitante THEN 1L ELSE 0L END),
            SUM(CASE WHEN p.golesLocal < p.golesVisitante THEN 1L ELSE 0L END),
            SUM(CAST(p.golesLocal AS long)),
            SUM(CAST(p.golesVisitante AS long)),
            SUM(CASE 
                WHEN p.golesLocal > p.golesVisitante THEN 3L 
                WHEN p.golesLocal = p.golesVisitante THEN 1L 
                ELSE 0L 
            END)
        )
        FROM Partido p
        WHERE p.temporada.id = :temporadaId
          AND p.estado = :estadoFinalizado
        GROUP BY p.equipo_local.id, p.equipo_local.nombre
    """)
    List<EstadisticasEquipo> getEstadisticasLocal(
        @Param("temporadaId") Long temporadaId,
        @Param("estadoFinalizado") EstadoPartido estadoFinalizado
    );

    // IA
    @Query("""
        SELECT new com.adat.liga_futbol.dto.EstadisticasEquipo(
            p.equipo_visitante.id,
            p.equipo_visitante.nombre,
            SUM(CASE WHEN p.golesVisitante > p.golesLocal THEN 1L ELSE 0L END),
            SUM(CASE WHEN p.golesVisitante = p.golesLocal THEN 1L ELSE 0L END),
            SUM(CASE WHEN p.golesVisitante < p.golesLocal THEN 1L ELSE 0L END),
            SUM(CAST(p.golesVisitante AS long)),
            SUM(CAST(p.golesLocal AS long)),
            SUM(CASE 
                WHEN p.golesVisitante > p.golesLocal THEN 3L 
                WHEN p.golesVisitante = p.golesLocal THEN 1L 
                ELSE 0L 
            END)
        )
        FROM Partido p
        WHERE p.temporada.id = :temporadaId
          AND p.estado = :estadoFinalizado
        GROUP BY p.equipo_visitante.id, p.equipo_visitante.nombre
    """)
    List<EstadisticasEquipo> getEstadisticasVisitante(
        @Param("temporadaId") Long temporadaId,
        @Param("estadoFinalizado") EstadoPartido estadoFinalizado
    );
}
