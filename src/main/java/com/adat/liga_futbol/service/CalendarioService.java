package com.adat.liga_futbol.service;

import com.adat.liga_futbol.repository.PartidoRepository;
import com.adat.liga_futbol.repository.TemporadaRepository;

public class CalendarioService {
    private TemporadaRepository temporadaRepo;
    private PartidoRepository partidoRepo;


    public CalendarioService(TemporadaRepository temporadaRepo, PartidoRepository partidoRepo) {
        this.temporadaRepo = temporadaRepo;
        this.partidoRepo = partidoRepo;
    }

    
<<<<<<< HEAD
}
=======
}
>>>>>>> 23727f6 (Comentarios consultas)
