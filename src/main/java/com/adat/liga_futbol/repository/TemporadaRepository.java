package com.adat.liga_futbol.repository;



import org.springframework.data.jpa.repository.JpaRepository;

import com.adat.liga_futbol.model.Temporada;

public interface TemporadaRepository extends JpaRepository<Temporada, Long> {
}