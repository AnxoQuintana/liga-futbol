package com.adat.liga_futbol;

import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import com.adat.liga_futbol.service.CalendarioService;

@Configuration
public class CalendarioCommandLineRunner {

    @Bean
    CommandLineRunner ejecutarGeneracionCalendario(CalendarioService calendarioService) {
        return args -> {
            Long temporadaId = 1L;
            var partidos = calendarioService.generarCalendarioTemporada4Equipos(temporadaId);
            System.out.println("Partidos generados: " + partidos.size());
        };
    }
}