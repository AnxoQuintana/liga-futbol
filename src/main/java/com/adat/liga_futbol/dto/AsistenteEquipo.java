package com.adat.liga_futbol.dto;

// IA
public record AsistenteEquipo(
    String nombreEquipo,
    Long jugadorId,
    String nombre,
    String apellidos,
    Long totalAsistencias
) {}
