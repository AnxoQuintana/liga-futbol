package com.adat.liga_futbol.repository;

import java.util.List;

import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.adat.liga_futbol.dto.AsistenteEquipo;
import com.adat.liga_futbol.dto.Goleador;
import com.adat.liga_futbol.model.Gol;

public interface GolRepository extends JpaRepository<Gol, Long> {
    // IA
    // 10 máximos goleadores de una temporada (sin contar propia puerta)
    @Query("""
        SELECT new com.adat.liga_futbol.dto.Goleador(
            g.goleador.id,
            g.goleador.nombre,
            g.goleador.apellidos,
            g.goleador.equipo.nombre,
            COUNT(g)
        )
        FROM Gol g
        WHERE g.partido.temporada.id = :temporadaId AND g.enPropiaPuerta = false
        GROUP BY g.goleador.id, g.goleador.nombre, g.goleador.apellidos, g.goleador.equipo.nombre
        ORDER BY COUNT(g) DESC
    """)
    List<Goleador> findTopGoleadoresByTemporada(
        @Param("temporadaId") Long temporadaId,
        Pageable pageable
    );

    // IA
    // Jugador con más asistencias de cada equipo
    @Query("""
        SELECT new com.adat.liga_futbol.dto.AsistenteEquipo(
            g.asistente.equipo.nombre,
            g.asistente.id,
            g.asistente.nombre,
            g.asistente.apellidos,
            COUNT(g)
        )
        FROM Gol g
        WHERE g.asistente IS NOT NULL
        GROUP BY g.asistente.equipo.id, g.asistente.equipo.nombre,
            g.asistente.id, g.asistente.nombre, g.asistente.apellidos
        HAVING COUNT(g) >= ALL (
            SELECT COUNT(g2)
            FROM Gol g2
            WHERE g2.asistente.equipo.id = g.asistente.equipo.id
            GROUP BY g2.asistente.id
        )
        ORDER BY g.asistente.equipo.nombre ASC
    """)
    List<AsistenteEquipo> findMaximosAsistentesPorEquipo();
}
