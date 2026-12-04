package com.adat.liga_futbol.dto;

public record RentabilidadJugador(
    Long jugadorId,
    String nombreCompleto,
    String equipo,
    Double salarioAnual,
    Long golesMarcados,
    Double costePorGol
) {}
