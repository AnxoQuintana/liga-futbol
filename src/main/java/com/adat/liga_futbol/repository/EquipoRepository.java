package com.adat.liga_futbol.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.adat.liga_futbol.model.Equipo;
import com.adat.liga_futbol.model.EstadoPartido;

public interface EquipoRepository extends JpaRepository<Equipo, Long> {
    // Equipos que no han perdido ni un solo partido en casa en la temporada
    @Query("""
        SELECT e FROM Equipo e
        WHERE EXISTS (
            SELECT p FROM Partido p 
            WHERE p.equipo_local = e AND p.temporada.id = :temporadaId AND p.estado = :estadoFinalizado
        )
        AND NOT EXISTS (
            SELECT p FROM Partido p
            WHERE p.equipo_local = e
              AND p.temporada.id = :temporadaId
              AND p.estado = :estadoFinalizado
              AND p.golesLocal < p.golesVisitante
        )
    """)
    List<Equipo> findFortinesInvictosLocal(
        @Param("temporadaId") Long temporadaId,
        @Param("estadoFinalizado") EstadoPartido estadoFinalizado
    );
}
