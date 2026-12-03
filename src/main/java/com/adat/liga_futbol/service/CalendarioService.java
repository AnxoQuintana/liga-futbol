package com.adat.liga_futbol.service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.adat.liga_futbol.model.Equipo;
import com.adat.liga_futbol.model.EstadoPartido;
import com.adat.liga_futbol.model.Partido;
import com.adat.liga_futbol.model.Temporada;
import com.adat.liga_futbol.repository.PartidoRepository;
import com.adat.liga_futbol.repository.TemporadaRepository;

@Service
public class CalendarioService {

    private final TemporadaRepository temporadaRepository;
    private final PartidoRepository partidoRepository;

    public CalendarioService(TemporadaRepository temporadaRepository,
            PartidoRepository partidoRepository) {
        this.temporadaRepository = temporadaRepository;
        this.partidoRepository = partidoRepository;
    }

<<<<<<< HEAD
    
<<<<<<< HEAD
}
=======
}
>>>>>>> 23727f6 (Comentarios consultas)
=======
    @Transactional
    public List<Partido> generarCalendarioTemporada4Equipos(Long temporadaId) {
        Temporada temporada = temporadaRepository.findById(temporadaId)
                .orElseThrow(() -> new IllegalArgumentException("No existe la temporada con id: " + temporadaId));

        if (partidoRepository.hayPartidosEnTemporada(temporadaId)) {
            throw new IllegalStateException("La temporada ya tiene un calendario generado.");
        }

        List<Equipo> equipos = temporada.getEquipos();
        if (equipos == null || equipos.size() != 4) {
            throw new IllegalArgumentException("La temporada debe tener exactamente 4 equipos asignados.");
        }

        int numEquipos = equipos.size(); // 4
        int jornadasIda = numEquipos - 1; // 3
        int partidosPorJornada = numEquipos / 2; // 2

        List<Partido> calendario = new ArrayList<>();
        List<Partido> partidosIda = new ArrayList<>();
        List<Equipo> rotacion = new ArrayList<>(equipos);

        // Jornadas 1 a 3 (IDA)
        for (int jornada = 1; jornada <= jornadasIda; jornada++) {
            LocalDateTime fechaJornada = temporada.getFechaInicio()
                    .plusWeeks(jornada - 1L)
                    .atTime(18, 0);

            for (int i = 0; i < partidosPorJornada; i++) {
                Equipo eqA = rotacion.get(i);
                Equipo eqB = rotacion.get(numEquipos - 1 - i);

                Equipo local = ((jornada + i) % 2 == 0) ? eqA : eqB;
                Equipo visitante = ((jornada + i) % 2 == 0) ? eqB : eqA;

                Partido partidoIda = crearPartido(temporada, jornada, fechaJornada, local, visitante);
                partidosIda.add(partidoIda);
                calendario.add(partidoIda);
            }

            Equipo ultimo = rotacion.remove(rotacion.size() - 1);
            rotacion.add(1, ultimo);
        }

        // Jornadas 4 a 6 (VUELTA: invierte local y visitante)
        for (Partido ida : partidosIda) {
            int jornadaVuelta = ida.getJornada() + jornadasIda;
            LocalDateTime fechaVuelta = ida.getFechaHora().plusWeeks(jornadasIda);

            Partido partidoVuelta = crearPartido(
                    temporada,
                    jornadaVuelta,
                    fechaVuelta,
                    ida.getEquipo_visitante(),
                    ida.getEquipo_local());
            calendario.add(partidoVuelta);
        }

        List<Partido> guardados = partidoRepository.saveAll(calendario);
        temporada.setPartidos(guardados);
        return guardados;
    }

    public List<Partido> obtenerCalendario(Long temporadaId) {
        if (!temporadaRepository.existsById(temporadaId)) {
            throw new IllegalArgumentException("No existe la temporada con id: " + temporadaId);
        }
        return partidoRepository.findCalendarioPorTemporada(temporadaId);
    }

    private Partido crearPartido(Temporada temporada, int jornada, LocalDateTime fechaHora,
            Equipo local, Equipo visitante) {
        Partido partido = new Partido();
        partido.setTemporada(temporada);
        partido.setJornada(jornada);
        partido.setFechaHora(fechaHora);
        partido.setEquipo_local(local);
        partido.setEquipo_visitante(visitante);
        partido.setEstado(EstadoPartido.PROGRAMADO);
        return partido;
    }
}
>>>>>>> 1e4c61c (CalendarioService + temporadaRepository + métodos para buscar partidos en temporada)
