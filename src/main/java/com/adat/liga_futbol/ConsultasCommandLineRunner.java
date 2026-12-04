package com.adat.liga_futbol;

import java.time.LocalDate;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Scanner;

import org.springframework.boot.CommandLineRunner;
import org.springframework.core.annotation.Order;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Component;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.support.TransactionTemplate;

import com.adat.liga_futbol.dto.AsistenteEquipo;
import com.adat.liga_futbol.dto.DuoLetal;
import com.adat.liga_futbol.dto.EstadisticasEquipo;
import com.adat.liga_futbol.dto.Goleador;
import com.adat.liga_futbol.dto.RentabilidadJugador;
import com.adat.liga_futbol.dto.ResumenTemporada;
import com.adat.liga_futbol.model.Contrato;
import com.adat.liga_futbol.model.EstadoPartido;
import com.adat.liga_futbol.model.Jugador;
import com.adat.liga_futbol.model.Partido;
import com.adat.liga_futbol.repository.ContratoRepository;
import com.adat.liga_futbol.repository.GolRepository;
import com.adat.liga_futbol.repository.JugadorRepository;
import com.adat.liga_futbol.repository.PartidoRepository;
import com.adat.liga_futbol.repository.TemporadaRepository;
import com.adat.liga_futbol.service.CalendarioService;

@Component
@Order(2)
public class ConsultasCommandLineRunner implements CommandLineRunner {

    private final CalendarioService calendarioService;
    private final GolRepository golRepository;
    private final PartidoRepository partidoRepository;
    private final JugadorRepository jugadorRepository;
    private final ContratoRepository contratoRepository;
    private final TemporadaRepository temporadaRepository;
    private final TransactionTemplate transactionTemplate;

    public ConsultasCommandLineRunner(
            CalendarioService calendarioService,
            GolRepository golRepository,
            PartidoRepository partidoRepository,
            JugadorRepository jugadorRepository,
            ContratoRepository contratoRepository,
            TemporadaRepository temporadaRepository,
            PlatformTransactionManager transactionManager) {
        this.calendarioService = calendarioService;
        this.golRepository = golRepository;
        this.partidoRepository = partidoRepository;
        this.jugadorRepository = jugadorRepository;
        this.contratoRepository = contratoRepository;
        this.temporadaRepository = temporadaRepository;
        this.transactionTemplate = new TransactionTemplate(transactionManager);
        this.transactionTemplate.setReadOnly(true);
    }

    @Override
    public void run(String... args) {
        Scanner scanner = new Scanner(System.in);
        Long temporadaId = 1L;
        int opcion = -1;

        while (opcion != 0) {
            mostrarMenu(temporadaId);
            String entrada = scanner.nextLine().trim();

            try {
                opcion = Integer.parseInt(entrada);
            } catch (NumberFormatException e) {
                System.out.println("\n[!] Por favor, introduce un número válido.");
                continue;
            }

            if (opcion == 0) {
                System.out.println("\nSaliendo de la aplicación...");
                break;
            }

            if (opcion == 12) {
                System.out.print("Introduce el nuevo ID de temporada: ");
                try {
                    temporadaId = Long.parseLong(scanner.nextLine().trim());
                    System.out.println("Temporada activa cambiada a ID: " + temporadaId);
                } catch (NumberFormatException e) {
                    System.out.println("[!] ID no válido. Se mantiene la temporada " + temporadaId);
                }
                continue;
            }

            final int opcionSeleccionada = opcion;
            final Long tempActual = temporadaId;

            try {
                transactionTemplate.executeWithoutResult(status -> ejecutarOpcion(opcionSeleccionada, tempActual));
            } catch (Exception e) {
                System.out.println("\n[Error al ejecutar la consulta]: " + e.getMessage());
            }

            System.out.print("\nPulsa ENTER para volver al menú...");
            scanner.nextLine();
        }
    }

    private void mostrarMenu(Long temporadaId) {
        System.out.println("\n=================================================================");
        System.out.println("           MENÚ DE CONSULTAS - LIGA DE FÚTBOL (Temp. " + temporadaId + ")");
        System.out.println("=================================================================");
        System.out.println("  1. Resumen general de temporadas");
        System.out.println("  2. Calendario de la temporada");
        System.out.println("  3. Clasificación de la temporada (Local + Visitante)");
        System.out.println("  4. Top 10 Goleadores (Pichichi)");
        System.out.println("  5. Máximos asistentes por equipo");
        System.out.println("  6. Mejores socios (Dúos Asistente + Goleador)");
        System.out.println("  7. Goleadores más rentables (Coste por gol)");
        System.out.println("  8. Goleadores egoístas (Marcan pero nunca asisten)");
        System.out.println("  9. Mayores goleadas históricas (Top 5)");
        System.out.println(" 10. Masa salarial por equipo (A día de hoy)");
        System.out.println(" 11. Contratos próximos a vencer (Próximos 18 meses)");
        System.out.println(" 12. Cambiar ID de temporada activa");
        System.out.println("-----------------------------------------------------------------");
        System.out.println("  0. Salir");
        System.out.println("=================================================================");
        System.out.print("Elige una opción: ");
    }

    private void ejecutarOpcion(int opcion, Long temporadaId) {
        switch (opcion) {
            case 1 -> {
                imprimirCabecera("1. RESUMEN GENERAL DE TEMPORADAS");
                List<ResumenTemporada> resumenes = temporadaRepository
                        .obtenerResumenTemporadas(EstadoPartido.FINALIZADO);
                resumenes.forEach(r -> System.out.printf("[%d] %-20s (%-18s) | Partidos jugados: %2d | Goles: %3d%n",
                        r.temporadaId(), r.nombreTemporada(), r.competicion(), r.partidosJugados(), r.totalGoles()));
            }
            case 2 -> {
                imprimirCabecera("2. CALENDARIO DE LA TEMPORADA " + temporadaId);
                List<Partido> calendario = calendarioService.obtenerCalendario(temporadaId);
                calendario.forEach(p -> System.out.printf("Jornada %d | %-22s vs %-22s | Estado: %s%n",
                        p.getJornada(), p.getEquipo_local().getNombre(), p.getEquipo_visitante().getNombre(),
                        p.getEstado()));
            }
            case 3 -> {
                imprimirCabecera("3. CLASIFICACIÓN DE LA TEMPORADA " + temporadaId);
                mostrarClasificacion(temporadaId);
            }
            case 4 -> {
                imprimirCabecera("4. TOP 10 GOLEADORES (PICHICHI)");
                List<Goleador> goleadores = golRepository.findTopGoleadoresByTemporada(temporadaId,
                        PageRequest.of(0, 10));
                if (goleadores.isEmpty()) {
                    System.out.println("No hay goles registrados aún en esta temporada.");
                } else {
                    goleadores.forEach(g -> System.out.printf("%-25s (%-22s) -> %d goles%n",
                            g.nombre() + " " + g.apellidos(), g.nombreEquipo(), g.totalGoles()));
                }
            }
            case 5 -> {
                imprimirCabecera("5. MÁXIMOS ASISTENTES POR EQUIPO");
                List<AsistenteEquipo> asistentes = golRepository.findMaximosAsistentesPorEquipo();
                asistentes.forEach(a -> System.out.printf("%-22s -> %-25s (%d asistencias)%n",
                        a.nombreEquipo(), a.nombre() + " " + a.apellidos(), a.totalAsistencias()));
            }
            case 6 -> {
                imprimirCabecera("6. MEJORES SOCIOS (DÚOS ASISTENTE + GOLEADOR)");
                List<DuoLetal> duos = golRepository.findMejoresSocios(temporadaId, PageRequest.of(0, 5));
                if (duos.isEmpty()) {
                    System.out.println("No hay datos suficientes para esta temporada.");
                } else {
                    duos.forEach(d -> System.out.printf("%-22s | %-20s -> %-20s (%d goles juntos)%n",
                            d.equipo(), d.nombreAsistente(), d.nombreGoleador(), d.golesConjuntos()));
                }
            }
            case 7 -> {
                imprimirCabecera("7. GOLEADORES MÁS RENTABLES (COSTE POR GOL)");
                List<RentabilidadJugador> rentables = jugadorRepository.findGoleadoresMasRentables(temporadaId,
                        PageRequest.of(0, 5));
                if (rentables.isEmpty()) {
                    System.out.println("No hay goleadores con contrato vigente en esta temporada.");
                } else {
                    rentables.forEach(r -> System.out.printf(
                            "%-22s (%-20s) | Salario: %10.2f € | Goles: %2d | Coste/Gol: %10.2f €%n",
                            r.nombreCompleto(), r.equipo(), r.salarioAnual(), r.golesMarcados(), r.costePorGol()));
                }
            }
            case 8 -> {
                imprimirCabecera("8. GOLEADORES EGOÍSTAS (MARCAN PERO NUNCA ASISTEN)");
                List<Jugador> sinAsistencias = jugadorRepository.findGoleadoresSinAsistencias();
                if (sinAsistencias.isEmpty()) {
                    System.out.println("Todos los goleadores han dado al menos una asistencia.");
                } else {
                    sinAsistencias.forEach(j -> System.out.printf("- %s %s (Dorsal %d)%n",
                            j.getNombre(), j.getApellidos(), j.getDorsal()));
                }
            }
            case 9 -> {
                imprimirCabecera("9. MAYORES GOLEADAS HISTÓRICAS (TOP 5)");
                List<Partido> goleadas = partidoRepository.findMayoresGoleadas(PageRequest.of(0, 5));
                goleadas.forEach(p -> System.out.printf("J%d: %s %d - %d %s%n",
                        p.getJornada(), p.getEquipo_local().getNombre(), p.getGolesLocal(),
                        p.getGolesVisitante(), p.getEquipo_visitante().getNombre()));
            }
            case 10 -> {
                imprimirCabecera("10. MASA SALARIAL POR EQUIPO (A DÍA DE HOY)");
                List<Object[]> masasSalariales = contratoRepository.calcularMasaSalarialPorEquipo(LocalDate.now());
                for (Object[] fila : masasSalariales) {
                    String equipo = (String) fila[0];
                    Double masa = (Double) fila[1];
                    Long jugadores = (Long) fila[2];
                    System.out.printf("%-22s | Plantilla: %2d | Masa Salarial: %,.2f €%n", equipo, jugadores, masa);
                }
            }
            case 11 -> {
                imprimirCabecera("11. CONTRATOS PRÓXIMOS A VENCER (PRÓXIMOS 18 MESES)");
                LocalDate hoy = LocalDate.now();
                List<Contrato> porVencer = contratoRepository.findContratosProximosAVencer(hoy, hoy.plusMonths(18));
                if (porVencer.isEmpty()) {
                    System.out.println("No hay contratos próximos a vencer en ese plazo.");
                } else {
                    porVencer.forEach(c -> System.out.printf("%-22s | %-22s | Fin: %s | Salario: %,.2f €%n",
                            c.getJugador().getNombre() + " " + c.getJugador().getApellidos(),
                            c.getEquipo().getNombre(), c.getFechaFin(), c.getSalario()));
                }
            }
            default -> System.out.println("\n[!] Opción no reconocida. Elige un número del 0 al 12.");
        }
    }

    private void mostrarClasificacion(Long temporadaId) {
        List<EstadisticasEquipo> locales = partidoRepository.getEstadisticasLocal(temporadaId,
                EstadoPartido.FINALIZADO);
        List<EstadisticasEquipo> visitantes = partidoRepository.getEstadisticasVisitante(temporadaId,
                EstadoPartido.FINALIZADO);

        Map<Long, FilaClasificacion> tabla = new HashMap<>();

        for (EstadisticasEquipo loc : locales) {
            tabla.computeIfAbsent(loc.equipo_id(), id -> new FilaClasificacion(loc.nombreEquipo())).sumar(loc);
        }
        for (EstadisticasEquipo vis : visitantes) {
            tabla.computeIfAbsent(vis.equipo_id(), id -> new FilaClasificacion(vis.nombreEquipo())).sumar(vis);
        }

        if (tabla.isEmpty()) {
            System.out.println("No hay partidos FINALIZADOS en esta temporada para calcular la clasificación.");
            return;
        }

        System.out.printf("%-3s %-22s %3s %3s %3s %3s %4s %4s %4s %4s%n",
                "POS", "EQUIPO", "PJ", "PG", "PE", "PP", "GF", "GC", "DG", "PTS");
        System.out.println("-".repeat(65));

        List<FilaClasificacion> ordenada = tabla.values().stream()
                .sorted(Comparator.comparingLong(FilaClasificacion::getPuntos).reversed()
                        .thenComparingLong(FilaClasificacion::getDiferenciaGoles).reversed()
                        .thenComparingLong(f -> f.gf).reversed())
                .toList();

        int pos = 1;
        for (FilaClasificacion f : ordenada) {
            System.out.printf("%-3d %-22s %3d %3d %3d %3d %4d %4d %4d %4d%n",
                    pos++, f.nombre, f.getPj(), f.pg, f.pe, f.pp, f.gf, f.gc, f.getDiferenciaGoles(), f.puntos);
        }
    }

    private void imprimirCabecera(String titulo) {
        System.out.println("\n=================================================================");
        System.out.println(" " + titulo);
        System.out.println("=================================================================");
    }

    private static class FilaClasificacion {
        String nombre;
        long pg, pe, pp, gf, gc, puntos;

        FilaClasificacion(String nombre) {
            this.nombre = nombre;
        }

        void sumar(EstadisticasEquipo e) {
            this.pg += e.ganados();
            this.pe += e.empatados();
            this.pp += e.perdidos();
            this.gf += e.golesFavor();
            this.gc += e.golesContra();
            this.puntos += e.puntos();
        }

        long getPj() {
            return pg + pe + pp;
        }

        long getDiferenciaGoles() {
            return gf - gc;
        }

        long getPuntos() {
            return puntos;
        }
    }
}
