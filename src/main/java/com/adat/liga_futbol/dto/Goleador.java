package com.adat.liga_futbol.dto;

// IA
public record Goleador(
    Long jugadorId,
    String nombre,
    String apellidos,
    String nombreEquipo,
    Long totalGoles
) {}
