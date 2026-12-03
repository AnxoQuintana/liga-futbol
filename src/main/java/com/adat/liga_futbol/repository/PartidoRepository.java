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
    /*
     * Para sacar la tabla de clasificación, dividimos esta consulta en dos porque
     * en Partido un mismo equipo puede aparecer en dos columnas distintas (como
     * local o visitante), y JPQL no permite hacer UNION entre consultas.
     * Las dos siguen la misma lógica cambiando únicamente qué equipo evalúan:
     * 1) En lugar de devolver entidades Partido, JPQL invoca el constructor del DTO
     * por cada resultado y le pasa los valores ya calculados.
     * 2) JPQL no tiene una función COUNT_IF. Para contar victorias, empates o
     * derrotas en una sola pasada, evaluamos el marcador de cada partido: si se
     * cumple la condición suma 1 (con L -> tipo Long), y si no, suma 0. Lo mismo
     * ocurre con los puntos, sumando 3L (V), 1L (E) o 0L (D).
     * 3) Los atributos golesLocal y golesVisitante son Integer, pero nuestro DTO
     * espera Long. Al hacer CAST(... AS long) garantizamos que el tipo de dato
     * coincida con la firma del constructor del DTO.
     * 4) Filtra los partidos por la temporada solicitada (p.temporada.id =
     * :temporadaId) y asegura que solo se cuenten encuentros ya jugados (p.estado =
     * :estadoFinalizado).
     * 5) Junta todos los partidos en los que un mismo equipo jugó en casa y colapsa
     * sus resultados en una única fila con los totales sumados.
     */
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
            @Param("estadoFinalizado") EstadoPartido estadoFinalizado);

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

    @Query("SELECT COUNT(p) > 0 FROM Partido p WHERE p.temporada.id = :temporadaId")
    boolean hayPartidosEnTemporada(@Param("temporadaId") Long temporadaId);

    @Query("SELECT p FROM Partido p WHERE p.temporada.id = :temporadaId ORDER BY p.jornada ASC, p.id ASC")
    List<Partido> findCalendarioPorTemporada(@Param("temporadaId") Long temporadaId);
}
