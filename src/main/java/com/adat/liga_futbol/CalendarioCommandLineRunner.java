package com.adat.liga_futbol;

import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.annotation.Order;

import com.adat.liga_futbol.service.CalendarioService;

@Configuration
public class CalendarioCommandLineRunner {
    @Bean
    @Order(1)
    CommandLineRunner ejecutarGeneracionCalendario(CalendarioService calendarioService) {
        return args -> {
            Long temporadaId = 1L;
            try {
                var partidos = calendarioService.generarCalendarioTemporada4Equipos(temporadaId);
                System.out.println("Partidos generados: " + partidos.size());
            } catch (IllegalStateException e) {
                System.out.println("Aviso calendario: " + e.getMessage());
            }
        };
    }
}