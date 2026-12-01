package com.adat.liga_futbol.dto;

// IA
public record EstadisticasEquipo(
    Long equipo_id,
    String nombreEquipo,
    Long ganados,
    Long empatados,
    Long perdidos,
    Long golesFavor,
    Long golesContra,
    Long puntos
) {}
