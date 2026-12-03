package com.adat.liga_futbol.repository;

<<<<<<< HEAD
<<<<<<< HEAD
/**
 * TemporadaRepository
 */
=======
>>>>>>> 23727f6 (Comentarios consultas)
public class TemporadaRepository {
=======
import org.springframework.data.jpa.repository.JpaRepository;
>>>>>>> 1e4c61c (CalendarioService + temporadaRepository + métodos para buscar partidos en temporada)

import com.adat.liga_futbol.model.Temporada;

public interface TemporadaRepository extends JpaRepository<Temporada, Long> {
}