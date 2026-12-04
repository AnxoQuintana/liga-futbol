package com.adat.liga_futbol.dto;

public record ResumenTemporada(
    Long temporadaId,
    String nombreTemporada,
    String competicion,
    Long partidosJugados,
    Long totalGoles
) {}
