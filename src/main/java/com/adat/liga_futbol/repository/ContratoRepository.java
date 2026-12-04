package com.adat.liga_futbol.repository;

import java.time.LocalDate;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.adat.liga_futbol.model.Contrato;

public interface ContratoRepository extends JpaRepository<Contrato, Long> {
    // Masa salarial total de cada equipo en una fecha determinada
    @Query("""
        SELECT c.equipo.nombre, SUM(c.salario) as masaSalarial, COUNT(c.jugador) as plantillaSize
        FROM Contrato c
        WHERE :fechaConsulta BETWEEN c.fechaInicio AND c.fechaFin
        GROUP BY c.equipo.id, c.equipo.nombre
        ORDER BY masaSalarial DESC
    """)
    List<Object[]> calcularMasaSalarialPorEquipo(@Param("fechaConsulta") LocalDate fechaConsulta);

    // Jugadores cuyo contrato vence pronto (agentes libres potenciales)
    @Query("""
        SELECT c FROM Contrato c
        JOIN FETCH c.jugador j
        JOIN FETCH c.equipo e
        WHERE c.fechaFin BETWEEN :hoy AND :fechaLimite
        ORDER BY c.fechaFin ASC
    """)
    List<Contrato> findContratosProximosAVencer(
        @Param("hoy") LocalDate hoy, 
        @Param("fechaLimite") LocalDate fechaLimite
    );
}
