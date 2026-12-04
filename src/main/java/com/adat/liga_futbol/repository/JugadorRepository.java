package com.adat.liga_futbol.repository;

import java.util.List;

import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.adat.liga_futbol.dto.RentabilidadJugador;
import com.adat.liga_futbol.model.Jugador;

public interface JugadorRepository extends JpaRepository<Jugador, Long> {
    // Jugadores que han marcado gol pero nunca han dado una asistencia
    @Query("""
                SELECT DISTINCT g.goleador FROM Gol g
                WHERE g.enPropiaPuerta = false
                  AND g.goleador.id NOT IN (
                      SELECT g2.asistente.id FROM Gol g2 WHERE g2.asistente IS NOT NULL
                  )
            """)
    List<Jugador> findGoleadoresSinAsistencias();

    // Jugadores que han pasado por más equipos distintos
    @Query("""
                SELECT c.jugador FROM Contrato c
                GROUP BY c.jugador
                HAVING COUNT(DISTINCT c.equipo.id) >= :minEquipos
                ORDER BY COUNT(DISTINCT c.equipo.id) DESC
            """)
    List<Jugador> findTrotamundos(@Param("minEquipos") Long minEquipos);

    // Agentes libres actuales (jugadores sin ningún contrato vigente hoy)
    @Query("""
                SELECT j FROM Jugador j
                WHERE NOT EXISTS (
                    SELECT c FROM Contrato c
                    WHERE c.jugador = j
                      AND CURRENT_DATE BETWEEN c.fechaInicio AND c.fechaFin
                )
                ORDER BY j.apellidos ASC
            """)
    List<Jugador> findAgentesLibres();

    // Rentabilidad: cuánto le cuesta cada gol al club según el salario del jugador
    @Query("""
                SELECT new com.adat.liga_futbol.dto.RentabilidadJugador(
                    j.id,
                    CONCAT(j.nombre, ' ', j.apellidos),
                    c.equipo.nombre,
                    c.salario,
                    COUNT(g),
                    (c.salario / COUNT(g))
                )
                FROM Gol g
                JOIN g.goleador j
                JOIN Contrato c ON c.jugador = j AND c.equipo = g.equipo
                WHERE g.partido.temporada.id = :temporadaId
                  AND g.enPropiaPuerta = false
                  AND CURRENT_DATE BETWEEN c.fechaInicio AND c.fechaFin
                GROUP BY j.id, j.nombre, j.apellidos, c.equipo.nombre, c.salario
                ORDER BY (c.salario / COUNT(g)) ASC
            """)
    List<RentabilidadJugador> findGoleadoresMasRentables(
            @Param("temporadaId") Long temporadaId,
            Pageable pageable);
}
