-- 1. COMPETICIONES
INSERT INTO competiciones (id, nombre, pais) VALUES
(1, 'Primera División', 'España'),
(2, 'Copa del Rey', 'España');


-- 2. ENTRENADORES (licencia UNIQUE)
INSERT INTO entrenadores (id, nombre, apellidos, licencia) VALUES
(1, 'Carlos', 'Mendoza', 'UEFA-PRO-1001'),
(2, 'Javier', 'Ríos', 'UEFA-PRO-1002'),
(3, 'Elena', 'Vázquez', 'UEFA-PRO-1003'),
(4, 'Diego', 'Serrano', 'UEFA-PRO-1004');


-- 3. ESTADIOS
INSERT INTO estadios (id, nombre, ciudad, capacidad) VALUES
(1, 'Estadio Metropolitano Norte', 'Madrid', 68000),
(2, 'Arena del Mediterráneo', 'Valencia', 49500),
(3, 'Estadio Olímpico Sur', 'Sevilla', 57000),
(4, 'Estadio Municipal Ría', 'Vigo', 29000);


-- 4. EQUIPOS (entrenador_id UNIQUE)
INSERT INTO equipos (id, nombre, ciudad, anio_fundacion, escudo_url, entrenador_id, estadio_id) VALUES
(1, 'Atlético Capital', 'Madrid', 1903, 'https://ejemplo.com/escudos/atletico_capital.png', 1, 1),
(2, 'Real Turia CF', 'Valencia', 1919, 'https://ejemplo.com/escudos/real_turia.png', 2, 2),
(3, 'Deportivo Guadalquivir', 'Sevilla', 1907, 'https://ejemplo.com/escudos/dep_guadalquivir.png', 3, 3),
(4, 'Celta Atlántico', 'Vigo', 1923, 'https://ejemplo.com/escudos/celta_atlantico.png', 4, 4);


-- 5. TEMPORADAS
INSERT INTO temporadas (id, nombre, fecha_inicio, fecha_fin, competicion_id) VALUES
(1, 'Temporada 2025/2026', '2025-08-15', '2026-05-24', 1),
(2, 'Temporada 2026/2027', '2026-08-14', '2027-05-23', 1);


-- 6. TEMPORADA_EQUIPOS
INSERT INTO temporada_equipos (temporada_id, equipo_id) VALUES
(1, 1),
(1, 2),
(1, 3),
(1, 4),
(2, 1),
(2, 2);


-- 7. JUGADORES (posicion: 0=Portero, 1=Defensa, 2=Centrocampista, 3=Delantero)
INSERT INTO jugadores (id, nombre, apellidos, dorsal, fecha_nacimiento, nacionalidad, posicion) VALUES
-- Atlético Capital
(1, 'Marcos', 'Ruiz', 1, '1996-03-12', 'España', 0),
(2, 'Lucas', 'Fernández', 4, '1998-07-22', 'Argentina', 1),
(3, 'Hugo', 'Navarro', 8, '2000-11-05', 'España', 2),
(4, 'Mateo', 'Silva', 9, '1999-02-18', 'Uruguay', 3),
-- Real Turia CF
(5, 'Alejandro', 'Gómez', 13, '1995-09-30', 'España', 0),
(6, 'Pablo', 'Ortega', 5, '1997-04-14', 'España', 1),
(7, 'Nicolás', 'Castillo', 10, '2001-06-25', 'Colombia', 2),
(8, 'Adrián', 'Morales', 11, '1998-12-03', 'España', 3),
-- Deportivo Guadalquivir
(9, 'Sergio', 'Delgado', 1, '1994-01-19', 'España', 0),
(10, 'Daniel', 'Herrera', 3, '1999-08-11', 'Brasil', 1),
(11, 'Iker', 'Soler', 6, '2002-05-09', 'España', 2),
(12, 'Álvaro', 'Reyes', 7, '1997-10-27', 'España', 3),
-- Celta Atlántico
(13, 'Brais', 'Méndez', 1, '1996-11-15', 'España', 0),
(14, 'Iago', 'Pérez', 2, '1998-03-29', 'España', 1),
(15, 'Martín', 'Iglesias', 14, '2000-09-02', 'Portugal', 2),
(16, 'Santi', 'Castro', 19, '2001-01-21', 'España', 3);


-- 8. CONTRATOS (vincula jugadores con equipos)
INSERT INTO contratos (id, fecha_inicio, fecha_fin, salario, equipo_id, jugador_id) VALUES
-- Atlético Capital (equipo_id = 1)
(1, '2024-07-01', '2027-06-30', 1200000.0, 1, 1),
(2, '2025-07-01', '2028-06-30', 1500000.0, 1, 2),
(3, '2024-07-01', '2027-06-30', 1800000.0, 1, 3),
(4, '2025-07-15', '2029-06-30', 2400000.0, 1, 4),
-- Real Turia CF (equipo_id = 2)
(5, '2023-07-01', '2026-06-30', 950000.0, 2, 5),
(6, '2024-07-01', '2027-06-30', 1100000.0, 2, 6),
(7, '2025-07-01', '2028-06-30', 1650000.0, 2, 7),
(8, '2024-08-01', '2027-06-30', 1900000.0, 2, 8),
-- Deportivo Guadalquivir (equipo_id = 3)
(9, '2023-07-01', '2026-06-30', 850000.0, 3, 9),
(10, '2024-07-01', '2027-06-30', 1050000.0, 3, 10),
(11, '2025-07-01', '2028-06-30', 1150000.0, 3, 11),
(12, '2024-07-10', '2027-06-30', 1450000.0, 3, 12),
-- Celta Atlántico (equipo_id = 4)
(13, '2024-07-01', '2027-06-30', 900000.0, 4, 13),
(14, '2025-07-01', '2028-06-30', 1000000.0, 4, 14),
(15, '2024-07-01', '2026-06-30', 1250000.0, 4, 15),
(16, '2025-07-01', '2029-06-30', 1550000.0, 4, 16);


-- 9. PARTIDOS (estado: 0=Programado, 1=En juego, 2=Finalizado, 3=Aplazado)
INSERT INTO partidos (id, jornada, fecha_hora, estado, goles_local, goles_visitante, local_id, visitante_id, temporada_id) VALUES
(1, 1, '2025-08-16 19:00:00', 2, 2, 1, 1, 2, 1),
(2, 1, '2025-08-17 21:00:00', 2, 1, 1, 3, 4, 1),
(3, 2, '2025-08-23 18:30:00', 2, 3, 0, 2, 3, 1),
(4, 2, '2025-08-24 20:00:00', 0, NULL, NULL, 4, 1, 1);


-- 10. GOLES (coherentes con los resultados de los partidos finalizados)
INSERT INTO goles (id, minuto, penalti, propia_puerta, partido_id, equipo_id, goleador_id, asistente_id) VALUES
-- Partido 1 (Atlético Capital 2 - 1 Real Turia CF)
(1, 23, 0, 0, 1, 1, 4, 3),
(2, 54, 1, 0, 1, 2, 8, 7),
(3, 81, 0, 0, 1, 1, 3, 2),
-- Partido 2 (Deportivo Guadalquivir 1 - 1 Celta Atlántico)
(4, 39, 0, 0, 2, 3, 12, 11),
(5, 67, 0, 0, 2, 4, 16, 15),
-- Partido 3 (Real Turia CF 3 - 0 Deportivo Guadalquivir)
(6, 12, 0, 0, 3, 2, 8, 7),
(7, 45, 0, 0, 3, 2, 7, 6),
(8, 76, 0, 1, 3, 2, 10, 8);