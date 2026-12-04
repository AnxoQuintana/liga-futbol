package com.adat.liga_futbol.repository;

import java.util.List;

import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.adat.liga_futbol.dto.AsistenteEquipo;
import com.adat.liga_futbol.dto.DuoLetal;
import com.adat.liga_futbol.dto.Goleador;
import com.adat.liga_futbol.model.Gol;

public interface GolRepository extends JpaRepository<Gol, Long> {
    // 10 máximos goleadores de una temporada (sin contar propia puerta)
    @Query("""
                SELECT new com.adat.liga_futbol.dto.Goleador(
                    g.goleador.id,
                    g.goleador.nombre,
                    g.goleador.apellidos,
                    g.equipo.nombre,
                    COUNT(g)
                )
                FROM Gol g
                WHERE g.partido.temporada.id = :temporadaId AND g.enPropiaPuerta = false
                GROUP BY g.goleador.id, g.goleador.nombre, g.goleador.apellidos, g.equipo.nombre
                ORDER BY COUNT(g) DESC
            """)
    List<Goleador> findTopGoleadoresByTemporada(
            @Param("temporadaId") Long temporadaId,
            Pageable pageable);

    // Jugador con más asistencias de cada equipo
    @Query("""
                SELECT new com.adat.liga_futbol.dto.AsistenteEquipo(
                    g.equipo.nombre,
                    g.asistente.id,
                    g.asistente.nombre,
                    g.asistente.apellidos,
                    COUNT(g)
                )
                FROM Gol g
                WHERE g.asistente IS NOT NULL
                GROUP BY g.equipo.id, g.equipo.nombre,
                    g.asistente.id, g.asistente.nombre, g.asistente.apellidos
                HAVING COUNT(g) >= ALL (
                    SELECT COUNT(g2)
                    FROM Gol g2
                    WHERE g2.equipo.id = g.equipo.id
                        AND g2.asistente IS NOT NULL
                    GROUP BY g2.asistente.id
                )
                ORDER BY g.equipo.nombre ASC
            """)
    List<AsistenteEquipo> findMaximosAsistentesPorEquipo();

    // Las mejores sociedades (pareja asistente + goleador con más goles juntos)
    @Query("""
                SELECT new com.adat.liga_futbol.dto.DuoLetal(
                    CONCAT(g.asistente.nombre, ' ', g.asistente.apellidos),
                    CONCAT(g.goleador.nombre, ' ', g.goleador.apellidos),
                    g.equipo.nombre,
                    COUNT(g)
                )
                FROM Gol g
                WHERE g.asistente IS NOT NULL
                  AND g.enPropiaPuerta = false
                  AND g.partido.temporada.id = :temporadaId
                GROUP BY g.asistente.id, g.asistente.nombre, g.asistente.apellidos,
                         g.goleador.id, g.goleador.nombre, g.goleador.apellidos,
                         g.equipo.nombre
                ORDER BY COUNT(g) DESC
            """)
    List<DuoLetal> findMejoresSocios(@Param("temporadaId") Long temporadaId, Pageable pageable);

    // Goles en el tiempo de descuento (minuto 90 o más) que decidieron partidos
    @Query("""
                SELECT g FROM Gol g
                JOIN FETCH g.goleador
                JOIN FETCH g.partido p
                JOIN FETCH p.equipo_local
                JOIN FETCH p.equipo_visitante
                WHERE g.minuto >= 90
                  AND g.enPropiaPuerta = false
                  AND (p.golesLocal - p.golesVisitante) <= 1
                ORDER BY g.minuto DESC
            """)
    List<Gol> findGolesDecisivosEnElDescuento();
}
