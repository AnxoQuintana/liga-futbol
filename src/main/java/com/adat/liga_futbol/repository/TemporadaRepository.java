package com.adat.liga_futbol.repository;



import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.adat.liga_futbol.dto.ResumenTemporada;
import com.adat.liga_futbol.model.EstadoPartido;
import com.adat.liga_futbol.model.Temporada;

public interface TemporadaRepository extends JpaRepository<Temporada, Long> {
    @Query("""
        SELECT new com.adat.liga_futbol.dto.ResumenTemporada(
            t.id,
            t.nombre,
            t.competicion.nombre,
            COUNT(p),
            COALESCE(SUM(CAST(p.golesLocal + p.golesVisitante AS long)), 0L)
        )
        FROM Temporada t
        LEFT JOIN Partido p ON p.temporada = t AND p.estado = :estadoFinalizado
        GROUP BY t.id, t.nombre, t.competicion.nombre
        ORDER BY t.fechaInicio DESC
    """)
    List<ResumenTemporada> obtenerResumenTemporadas(@Param("estadoFinalizado") EstadoPartido estadoFinalizado);
}